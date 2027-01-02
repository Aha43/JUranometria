package juranometria.bookmark.integration;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import juranometria.bookmark.BookmarkDocument;
import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.ChartTime;
import juranometria.bookmark.FieldDefinition;
import juranometria.bookmark.FieldValue;
import juranometria.bookmark.Library;
import juranometria.bookmark.LibraryState;
import juranometria.bookmark.Node;
import juranometria.bookmark.ObservedObject;
import juranometria.bookmark.Place;
import juranometria.bookmark.SavedView;
import juranometria.bookmark.Subject;

/**
 * The bookmark operations another program may use (#783, built in #781;
 * docs/decisions/bookmark-integration.md, sections 7 to 9). They know
 * nothing of a transport: records in, records out. The MCP adapter
 * translates to and from them and holds no rule of its own.
 *
 * <p><b>What they may do.</b> Read the library, in the detail the owner
 * allows, and write inside a review folder they made for a task: one
 * uniquely named folder, which is the owner's preview. There is no
 * deletion, no move out of the folder, no restore, no export, and no
 * change that would raise the library's format.
 *
 * <p><b>Retries.</b> Every item carries a key of the caller's own. An
 * entry's identity is derived from its task and that key, so the same
 * item sent again names the same entry, after a restart as before one.
 * What the operations last wrote for each key is kept beside the library
 * ({@link IntegrationState}), so an entry the owner has since edited, moved
 * out or deleted is recognised and left as the owner has it.
 *
 * <p>Nothing is held between calls: each reads the library and the
 * integration state under the library's lock and decides from them.
 */
public final class BookmarkOperations {

    /** The most items one {@link #put} takes. */
    public static final int MOST_ITEMS = 200;
    /** The deepest a folder may be inside its task folder. */
    public static final int DEEPEST = 8;

    private static final String REVIEW = " \u00b7 review";

    /** Names a caller might mean a Solar System body by; never looked up in the catalogue. */
    private static final Set<String> BODIES = Set.of("sun", "moon", "mercury", "venus", "earth", "mars",
            "jupiter", "saturn", "uranus", "neptune", "pluto", "io", "europa", "ganymede", "callisto",
            "titan", "phobos", "deimos", "triton", "sola", "solen", "m\u00e5nen", "merkur", "jorda",
            "jorden");

    /** The atlas's catalogue, as far as the operations need it. */
    public interface Catalogue {
        /** What the atlas finds for a query, best first; empty for nothing. */
        List<Candidate> search(String query);
    }

    /**
     * Something the atlas holds.
     *
     * @param label how the atlas names it ("M 33")
     * @param designations every designation that names it and nothing else
     *     ("M 33", "NGC 598"); an exact answer is one of these
     * @param described the descriptive text it was found in, if not by a designation
     */
    public record Candidate(String label, Subject subject, double raDegrees, double decDegrees,
                            List<String> designations, String described) {
    }

    /** Why an operation was refused; nothing was changed. */
    public static final class Refused extends Exception {
        private static final long serialVersionUID = 1L;

        public Refused(String why) {
            super(why);
        }
    }

    /** What {@link #status} reports. */
    public record Status(boolean enabled, IntegrationState.Reading reading, String library, String words,
                         int format, int bookmarks, int folders, String application) {
    }

    /** How {@link #lookup} answered. */
    public enum Answer { EXACT, UNCERTAIN, NONE }

    /** A lookup's result: one match when exact, candidates when uncertain, a reason when none. */
    public record Lookup(Answer answer, List<Candidate> candidates, String reason) {
    }

    /** A task as {@link #tasks} lists it. */
    public record TaskInfo(String task, String key, String title, Instant made, boolean present,
                           String folder, List<String> path, int entries) {
    }

    /** What {@link #openTask} did. */
    public record Opened(String task, String folder, boolean made, boolean over) {
    }

    /** The kinds of entry {@link #put} makes. */
    public enum Kind { FOLDER, BOOKMARK, OBSERVATION, OBJECT }

    /** A view as a caller gives it: a centre and the field it would like. */
    public record View(double raDegrees, double decDegrees, double fieldDegrees) {
    }

    /**
     * One item of a {@link #put}.
     *
     * @param key the caller's own name for the item, the same on every retry
     * @param in the key of the folder, or for an object the observation, it goes in; empty for the task folder
     * @param values text for fields the folder already has, by the field's name
     * @param replace replace an entry the owner edited, and only the edit the caller has seen: the
     *     entry's version as {@link #read} gave it. An entry changed since then is left as it is.
     *     Only on the owner's word
     * @param makeAgain make again an entry the owner deleted: only on the owner's word
     */
    public record Item(String key, Kind kind, Optional<String> in, String title, Optional<Subject> subject,
                       Optional<View> view, boolean wholeSky, Optional<Instant> time, Optional<Place> place,
                       Optional<String> note, Map<String, String> values, Optional<String> replace,
                       boolean makeAgain) {
        public Item {
            values = Map.copyOf(values);
        }
    }

    /** What became of an item. */
    public enum Outcome {
        /** A new entry. */
        CREATED,
        /** An entry the operations wrote, changed. */
        UPDATED,
        /** As it should be already; nothing written. */
        UNCHANGED,
        /** Edited by the owner since it was written: kept as the owner has it. */
        YOURS,
        /** Moved out of the review folder by the owner: left alone. */
        ACCEPTED,
        /** Deleted by the owner: not made again. */
        REMOVED,
        /** Of a call that died before it could be shown to have saved: not made, not replaced. */
        INTERRUPTED,
        /** Its folder or its observation is no longer in the review folder. */
        ORPHANED
    }

    /** One item's result. */
    public record Result(String key, Outcome outcome, String id, List<String> notes) {
    }

    /**
     * An entry as {@link #read} returns it. {@code key} is the caller's
     * own name for it, for an entry the operations wrote that is still in
     * its review folder: what a later session needs to address it again.
     * {@code version} comes with the key: what the entry is now, which a
     * caller hands back to replace an edit of the owner's it has seen.
     */
    public record Entry(String id, String in, String kind, String title, int entries,
                        Optional<Detail> detail, Optional<String> key, Optional<String> version) {
    }

    /** What is returned of an entry only where the owner allows. */
    public record Detail(Optional<Subject> subject, Optional<SavedView> view, Optional<Instant> time,
                         Optional<Place> place, Optional<String> note, Map<String, String> values) {
    }

    private final BookmarkLibrary library;
    private final IntegrationStore store;
    private final Catalogue catalogue;
    private final Clock clock;
    private final String application;

    public BookmarkOperations(BookmarkLibrary library, IntegrationStore store, Catalogue catalogue,
                              Clock clock, String application) {
        this.library = library;
        this.store = store;
        this.catalogue = catalogue;
        this.clock = clock;
        this.application = application;
    }

    // ------------------------------------------------------------ reading

    /** Whether the integration is on and the library usable; never refused. */
    public Status status() throws IOException {
        IntegrationState state = store.read();
        if (!state.enabled()) {
            // Off: the library is not so much as looked at.
            return new Status(false, state.reading(), "not read", "", 0, 0, 0, application);
        }
        library.refresh();
        return switch (library.state()) {
            case LibraryState.Available a -> new Status(state.enabled(), state.reading(), "available",
                    "", a.library().format(), a.library().bookmarks().size(),
                    a.library().folders().size(), application);
            case LibraryState.Newer n -> new Status(state.enabled(), state.reading(), "newer",
                    "the library was written by a newer JUranometria (" + n.writtenBy()
                            + ", bookmark format version " + n.version() + ")", n.version(), 0, 0,
                    application);
            case LibraryState.Unreadable u -> new Status(state.enabled(), state.reading(), "unreadable",
                    u.reason(), 0, 0, 0, application);
        };
    }

    /** The words for an integration that is off; the same wherever it is said. */
    public static String offWords() {
        return "The integration is off. The owner turns it on in JUranometria: Bookmarks, Library,"
                + " Integration\u2026";
    }

    /**
     * The tree, or one folder's subtree. Everywhere: identities, titles
     * and kinds, which is what finding a place needs. Notes, places,
     * times, views, subjects and field values only inside a review
     * folder, unless the owner allowed the whole library to be read.
     */
    public List<Entry> read(Optional<String> folderId) throws Refused, IOException {
        library.refresh();
        IntegrationState state = on(store.read());
        Library lib = available();
        List<Node> from = lib.root();
        String parent = BookmarkLibrary.ROOT;
        if (folderId.isPresent() && !BookmarkLibrary.ROOT.equals(folderId.get())) {
            if (!(lib.find(folderId.get()).orElse(null) instanceof Node.Folder f)) {
                throw new Refused("there is no folder " + folderId.get());
            }
            from = f.children();
            parent = f.id();
        }
        boolean everywhere = state.reading() == IntegrationState.Reading.LIBRARY;
        boolean inTask = everywhere;
        String task = null;
        for (Node.Folder ancestor : lib.folderPath(parent)) {
            if (state.tasks().containsKey(ancestor.id())) {
                inTask = true;
                task = ancestor.id();
            }
        }
        List<Entry> out = new ArrayList<>();
        list(lib, state, from, parent, inTask, task, out);
        return out;
    }

    private static void list(Library lib, IntegrationState state, List<Node> nodes, String parent,
                             boolean detailed, String task, List<Entry> out) {
        for (Node node : nodes) {
            switch (node) {
                case Node.Folder f -> {
                    boolean own = state.tasks().containsKey(f.id());
                    out.add(new Entry(f.id(), parent, "folder", f.title(), f.children().size(),
                            Optional.empty(), key(state, task, f.id()), version(lib, state, task, f.id())));
                    list(lib, state, f.children(), f.id(), detailed || own, own ? f.id() : task, out);
                }
                case Node.Bookmark b -> {
                    String kind = b.canHoldObjects() ? "observation"
                            : b.time().isPresent() ? "timed" : "untimed";
                    out.add(new Entry(b.id(), parent, kind, b.title(), b.objects().size(),
                            detailed ? Optional.of(new Detail(b.primary().or(
                                    () -> b.subjects().stream().findFirst()), Optional.of(b.view()),
                                    b.time().map(ChartTime::instant), b.place(), b.note(),
                                    named(lib, b.values()))) : Optional.empty(),
                            key(state, task, b.id()), version(lib, state, task, b.id())));
                    if (detailed) {
                        for (ObservedObject o : b.objects()) {
                            out.add(new Entry(o.id(), b.id(), "object", o.title(), 0,
                                    Optional.of(new Detail(o.target(), Optional.of(o.view()),
                                            Optional.empty(), Optional.empty(), o.note(),
                                            named(lib, o.values()))), key(state, task, o.id()),
                                    version(lib, state, task, o.id())));
                        }
                    }
                }
                case Node.Kept k -> out.add(new Entry(k.id(), parent, "needs-attention", "", 0,
                        Optional.empty(), Optional.empty(), Optional.empty()));
            }
        }
    }

    /** The version of an entry that has a key; none for any other. */
    private static Optional<String> version(Library lib, IntegrationState state, String task, String id) {
        return key(state, task, id).flatMap(k -> lib.version(id));
    }

    /** The key an entry was written under, if it is one of this task's and still inside its folder. */
    private static Optional<String> key(IntegrationState state, String task, String id) {
        if (task == null) {
            return Optional.empty();
        }
        return state.tasks().get(task).items().entrySet().stream()
                .filter(e -> e.getValue().id().equals(id)).map(Map.Entry::getKey).findFirst();
    }

    private static Map<String, String> named(Library lib, List<FieldValue> values) {
        Map<String, FieldDefinition> fields = lib.fields();
        Map<String, String> out = new LinkedHashMap<>();
        for (FieldValue v : values) {
            String name = fields.containsKey(v.fieldId()) ? fields.get(v.fieldId()).name()
                    : v.last().map(FieldValue.Last::name).orElse(v.fieldId());
            out.put(name, v.value());
        }
        return out;
    }

    /**
     * A name to the atlas's identity. {@link Answer#EXACT} only when the
     * query is a designation of exactly one thing; a name found some other
     * way is {@link Answer#UNCERTAIN} and nothing is chosen. A Solar
     * System body is never looked up: "Jupiter" must not become the
     * nebula named after it.
     */
    public Lookup lookup(String query) throws Refused, IOException {
        on(store.read());
        String wanted = plain(query);
        if (wanted.isEmpty()) {
            return new Lookup(Answer.NONE, List.of(), "nothing was asked for");
        }
        if (BODIES.contains(query.strip().toLowerCase(Locale.ROOT))) {
            return new Lookup(Answer.NONE, List.of(),
                    "Solar System bodies are not looked up in this version");
        }
        List<Candidate> found = catalogue.search(query.strip());
        List<Candidate> exact = found.stream()
                .filter(c -> c.designations().stream().anyMatch(d -> plain(d).equals(wanted))).toList();
        if (exact.size() == 1) {
            return new Lookup(Answer.EXACT, exact, "");
        }
        if (!found.isEmpty()) {
            return new Lookup(Answer.UNCERTAIN, exact.isEmpty() ? found : exact,
                    exact.isEmpty() ? "no designation is exactly this; these were found by name"
                            : "more than one thing has this designation");
        }
        return new Lookup(Answer.NONE, List.of(), "the atlas has nothing by this name");
    }

    private static String plain(String text) {
        String key = text.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
        // "Messier 33" is the designation M 33 written out.
        return key.matches("messier\\d+") ? "m" + key.substring("messier".length()) : key;
    }

    /** The review folders made so far, and where each is now. */
    public List<TaskInfo> tasks() throws Refused, IOException {
        library.refresh();
        IntegrationState state = on(store.read());
        Library lib = available();
        List<TaskInfo> out = new ArrayList<>();
        state.tasks().forEach((id, task) -> {
            if (lib.find(id).orElse(null) instanceof Node.Folder f) {
                List<String> path = lib.folderPath(id).stream().map(Node.Folder::title).toList();
                out.add(new TaskInfo(id, task.key(), task.title(), task.made(), true, f.title(),
                        path.subList(0, path.size() - 1), f.children().size()));
            } else {
                out.add(new TaskInfo(id, task.key(), task.title(), task.made(), false, "", List.of(), 0));
            }
        });
        return out;
    }

    // ------------------------------------------------------------ writing

    /**
     * The review folder for a task: the one made before for this key, or a
     * new one. A task whose folder the owner deleted is over: it is
     * reported so, and a new folder is made only with {@code startOver},
     * which a caller sets after asking the owner.
     */
    public Opened openTask(String key, String title, boolean startOver) throws Refused, IOException {
        String taskKey = key == null ? "" : key.strip();
        String named = title == null ? "" : title.strip();
        if (taskKey.isEmpty() || taskKey.length() > 200) {
            throw new Refused("a task has a key of 1 to 200 characters");
        }
        if (named.isEmpty() || named.length() > 200) {
            throw new Refused("a task has a title of 1 to 200 characters");
        }
        Opened[] opened = new Opened[1];
        Refused[] refused = new Refused[1];
        library.exclusively(() -> {
            try {
                IntegrationState state = settled(on(store.read()), available());
                Library lib = available();
                int generation = 0;
                for (Map.Entry<String, IntegrationState.Task> e : state.tasks().entrySet()) {
                    if (!e.getValue().key().equals(taskKey)) {
                        continue;
                    }
                    generation = Math.max(generation, e.getValue().generation());
                    if (lib.find(e.getKey()).orElse(null) instanceof Node.Folder f) {
                        opened[0] = new Opened(e.getKey(), f.title(), false, false);
                    }
                }
                if (opened[0] != null) {
                    return;
                }
                if (generation > 0 && !startOver) {
                    opened[0] = new Opened("", "", false, true);
                    return;
                }
                generation++;
                String id = derived("task", taskKey, Integer.toString(generation));
                String folder;
                if (lib.find(id).orElse(null) instanceof Node.Folder there) {
                    // Made by a call that died before it could record it.
                    folder = there.title();
                } else {
                    folder = unique(lib, named + REVIEW);
                    library.addFolderAs(id, BookmarkLibrary.ROOT, Integer.MAX_VALUE, folder);
                }
                store.write(state.withTask(id, new IntegrationState.Task(taskKey, named,
                        clock.instant(), generation, Map.of())));
                opened[0] = new Opened(id, folder, true, false);
            } catch (Refused why) {
                refused[0] = why;
            }
        });
        if (refused[0] != null) {
            throw refused[0];
        }
        return opened[0];
    }

    private static String unique(Library lib, String wanted) {
        Set<String> taken = new HashSet<>();
        lib.root().forEach(n -> {
            if (n instanceof Node.Folder f) {
                taken.add(f.title());
            }
        });
        String name = wanted;
        for (int n = 2; taken.contains(name); n++) {
            name = wanted + " " + n;
        }
        return name;
    }

    /**
     * Creates or updates entries inside a task's review folder: all that
     * are to be written, by one save, or - if any item is invalid - none.
     * The result says, for every item, what became of it.
     */
    public List<Result> put(String task, List<Item> items) throws Refused, IOException {
        if (items.size() > MOST_ITEMS) {
            throw new Refused("at most " + MOST_ITEMS + " items a call; this one has " + items.size());
        }
        List<Result> results = new ArrayList<>();
        Refused[] refused = new Refused[1];
        library.exclusively(() -> {
            try {
                results.addAll(putLocked(task, items));
            } catch (Refused why) {
                refused[0] = why;
            }
        });
        if (refused[0] != null) {
            throw refused[0];
        }
        return results;
    }

    /** One change the plan makes to the library. */
    private interface Write {
        void make() throws IOException;
    }

    private List<Result> putLocked(String taskId, List<Item> items) throws Refused, IOException {
        IntegrationState state = settled(on(store.read()), available());
        Library lib = available();
        IntegrationState.Task task = state.tasks().get(taskId);
        if (task == null) {
            throw new Refused("there is no task " + taskId + "; open one first");
        }
        if (!(lib.find(taskId).orElse(null) instanceof Node.Folder taskFolder)) {
            throw new Refused("the review folder of this task was deleted, so the task is over."
                    + " Ask the owner before starting it again.");
        }
        // Where everything inside the task folder is, and how deep.
        Map<String, String> parentOf = new HashMap<>();
        Map<String, Integer> depthOf = new HashMap<>();
        index(taskFolder, 0, parentOf, depthOf);

        Set<String> keys = new HashSet<>();
        for (Item item : items) {
            if (item.key() == null || item.key().isBlank() || item.key().length() > 300) {
                throw new Refused("every item has a key of 1 to 300 characters");
            }
            if (!keys.add(item.key())) {
                throw new Refused("the key " + item.key() + " is given twice in one call");
            }
        }

        List<Result> results = new ArrayList<>();
        List<Write> writes = new ArrayList<>();
        Map<String, IntegrationState.Item> predicted = new LinkedHashMap<>();
        // Entries this call will have made by the time a later item needs them.
        Map<String, Kind> toBe = new HashMap<>();
        Map<String, Integer> depthToBe = new HashMap<>();

        for (Item item : items) {
            String id = derived(taskId, item.key());
            List<String> notes = new ArrayList<>();
            String title = item.title() == null ? "" : item.title().strip();
            if (title.isEmpty()) {
                throw new Refused(item.key() + ": an entry has a title");
            }
            IntegrationState.Item written = task.items().get(item.key());
            boolean present = lib.find(id).isPresent() || lib.object(id).isPresent();
            boolean inside = parentOf.containsKey(id);

            if (present && !inside) {
                results.add(new Result(item.key(), Outcome.ACCEPTED, id, notes));
                continue;
            }
            if (present) {
                String current = lib.version(id).orElseThrow();
                boolean own = written != null && !written.interrupted()
                        && written.wrote().equals(current);
                if (!own && !item.replace().filter(current::equals).isPresent()) {
                    if (item.replace().isPresent()) {
                        // Asked to replace, but not what is there now: the
                        // owner changed it again after the caller read it.
                        notes.add("it has changed since the version given to replace; read it again"
                                + " and ask the owner before replacing it");
                    }
                    results.add(new Result(item.key(),
                            written != null && written.interrupted() ? Outcome.INTERRUPTED : Outcome.YOURS,
                            id, notes));
                    continue;
                }
                String next = update(lib, id, item, title, parentOf, current, notes, writes);
                if (next.equals(current)) {
                    results.add(new Result(item.key(), Outcome.UNCHANGED, id, notes));
                    writes.remove(writes.size() - 1);
                    if (!own) {
                        predicted.put(item.key(), new IntegrationState.Item(id, current));
                    }
                } else {
                    results.add(new Result(item.key(), Outcome.UPDATED, id, notes));
                    predicted.put(item.key(), new IntegrationState.Item(id, next));
                }
                continue;
            }
            if (written != null && !item.makeAgain()) {
                results.add(new Result(item.key(),
                        written.interrupted() ? Outcome.INTERRUPTED : Outcome.REMOVED, id, notes));
                continue;
            }
            // A new entry: its folder, or its observation, must be the
            // task's, as the tree now is or as this call makes it.
            String parentId = taskId;
            int parentDepth = 0;
            Kind parentKind = Kind.FOLDER;
            if (item.in().isPresent()) {
                parentId = derived(taskId, item.in().get());
                if (toBe.containsKey(parentId)) {
                    parentKind = toBe.get(parentId);
                    parentDepth = depthToBe.get(parentId);
                } else if (parentOf.containsKey(parentId)) {
                    Node there = lib.find(parentId).orElse(null);
                    parentKind = there instanceof Node.Folder ? Kind.FOLDER
                            : there instanceof Node.Bookmark b && b.canHoldObjects() ? Kind.OBSERVATION
                            : Kind.BOOKMARK;
                    parentDepth = depthOf.get(parentId);
                } else {
                    notes.add("its place, " + item.in().get() + ", is not in the review folder");
                    results.add(new Result(item.key(), Outcome.ORPHANED, id, notes));
                    continue;
                }
            }
            String next = create(lib, id, item, title, parentId, parentKind, parentDepth, notes, writes);
            toBe.put(id, item.kind());
            depthToBe.put(id, parentDepth + 1);
            results.add(new Result(item.key(), Outcome.CREATED, id, notes));
            predicted.put(item.key(), new IntegrationState.Item(id, next));
        }

        if (writes.isEmpty()) {
            if (!predicted.isEmpty()) {
                // Nothing to save in the library, but an entry was found
                // as it should be that had no record: it has one now.
                Map<String, IntegrationState.Item> all = new LinkedHashMap<>(task.items());
                all.putAll(predicted);
                store.write(state.withTask(taskId, task.with(all)));
            }
            return results;
        }
        // Said first, so a call that dies after this can be settled by
        // the next: which entries it was about to save, as which versions.
        store.write(state.withPending(Optional.of(new IntegrationState.Pending(taskId, predicted))));
        library.inOne(() -> {
            for (Write write : writes) {
                write.make();
            }
        });
        Library after = available();
        Map<String, IntegrationState.Item> all = new LinkedHashMap<>(task.items());
        predicted.forEach((key, item) -> all.put(key, new IntegrationState.Item(item.id(),
                after.version(item.id()).orElse(item.wrote()))));
        store.write(state.withTask(taskId, task.with(all)).withPending(Optional.empty()));
        return results;
    }

    private static void index(Node.Folder folder, int depth, Map<String, String> parentOf,
                              Map<String, Integer> depthOf) {
        for (Node child : folder.children()) {
            parentOf.put(child.id(), folder.id());
            depthOf.put(child.id(), depth + 1);
            if (child instanceof Node.Folder f) {
                index(f, depth + 1, parentOf, depthOf);
            } else if (child instanceof Node.Bookmark b) {
                for (ObservedObject o : b.objects()) {
                    parentOf.put(o.id(), b.id());
                    depthOf.put(o.id(), depth + 2);
                }
            }
        }
    }

    /** Plans an update; returns the version the entry will then have. */
    private String update(Library lib, String id, Item item, String title, Map<String, String> parentOf,
                          String current, List<String> notes, List<Write> writes) throws Refused {
        Optional<Library.Held> held = lib.object(id);
        if (held.isPresent()) {
            if (item.kind() != Kind.OBJECT) {
                throw new Refused(item.key() + ": this key is an object inside an observation");
            }
            BookmarkLibrary.ObjectDraft draft = objectDraft(lib, item, title,
                    parentOf.get(held.get().observation().id()), notes);
            writes.add(() -> library.updateObject(id, draft, current));
            return BookmarkDocument.version(new ObservedObject(id, draft.title(), draft.view(),
                    draft.target(), draft.note(), draft.values()));
        }
        Node node = lib.find(id).orElseThrow();
        if (node instanceof Node.Folder f) {
            if (item.kind() != Kind.FOLDER) {
                throw new Refused(item.key() + ": this key is a folder");
            }
            writes.add(() -> library.rename(id, title, current));
            return BookmarkDocument.version(new Node.Folder(id, title, f.fields(), List.of()));
        }
        if (!(node instanceof Node.Bookmark b) || item.kind() == Kind.FOLDER || item.kind() == Kind.OBJECT) {
            throw new Refused(item.key() + ": this key is a bookmark");
        }
        BookmarkLibrary.Draft draft = draft(lib, item, title, parentOf.get(id), notes);
        if (!b.objects().isEmpty() && !Node.Bookmark.canHoldObjects(draft.time(), draft.place())) {
            throw new Refused(item.key() + ": it holds objects, so it keeps its observation time"
                    + " and its place");
        }
        writes.add(() -> library.update(id, draft, current));
        return BookmarkDocument.version(new Node.Bookmark(id, draft.title(), draft.view(),
                draft.subjects(), draft.primary(), draft.time(), draft.place(), draft.note(),
                draft.values(), List.of()));
    }

    /** Plans a new entry; returns the version it will have. */
    private String create(Library lib, String id, Item item, String title, String parentId,
                          Kind parentKind, int parentDepth, List<String> notes, List<Write> writes)
            throws Refused {
        if (item.kind() == Kind.OBJECT) {
            if (parentKind != Kind.OBSERVATION) {
                throw new Refused(item.key() + ": an object goes inside an observation, a bookmark"
                        + " with an observation time and a place");
            }
            if (lib.format() < Library.WITH_OBJECTS) {
                throw new Refused(item.key() + ": an object inside an observation would make this"
                        + " library format version " + Library.WITH_OBJECTS + ", which an older"
                        + " JUranometria cannot open. Nothing was saved. The owner adds the first"
                        + " one in JUranometria, which asks first.");
            }
            BookmarkLibrary.ObjectDraft draft = objectDraft(lib, item, title,
                    lib.find(parentId).isPresent() ? parentFolder(lib, parentId) : null, notes);
            writes.add(() -> library.addObjectAs(id, parentId, Integer.MAX_VALUE, draft));
            return BookmarkDocument.version(new ObservedObject(id, draft.title(), draft.view(),
                    draft.target(), draft.note(), draft.values()));
        }
        if (parentKind != Kind.FOLDER) {
            throw new Refused(item.key() + ": only an object goes inside a bookmark");
        }
        if (item.kind() == Kind.FOLDER) {
            if (parentDepth + 1 > DEEPEST) {
                throw new Refused(item.key() + ": folders inside a review folder go at most "
                        + DEEPEST + " deep");
            }
            writes.add(() -> library.addFolderAs(id, parentId, Integer.MAX_VALUE, title));
            return BookmarkDocument.version(new Node.Folder(id, title, List.of(), List.of()));
        }
        BookmarkLibrary.Draft draft = draft(lib, item, title,
                lib.find(parentId).isPresent() ? parentId : null, notes);
        writes.add(() -> library.addAs(id, parentId, Integer.MAX_VALUE, draft));
        return BookmarkDocument.version(new Node.Bookmark(id, draft.title(), draft.view(),
                draft.subjects(), draft.primary(), draft.time(), draft.place(), draft.note(),
                draft.values(), List.of()));
    }

    private static String parentFolder(Library lib, String bookmarkId) {
        return folderOf(lib.root(), BookmarkLibrary.ROOT, bookmarkId);
    }

    private static String folderOf(List<Node> nodes, String parent, String id) {
        for (Node n : nodes) {
            if (n.id().equals(id)) {
                return parent;
            }
            if (n instanceof Node.Folder f) {
                String inner = folderOf(f.children(), f.id(), id);
                if (inner != null) {
                    return inner;
                }
            }
        }
        return null;
    }

    private BookmarkLibrary.Draft draft(Library lib, Item item, String title, String folderId,
                                        List<String> notes) throws Refused {
        Optional<Subject> subject = subject(item);
        Optional<ChartTime> time = item.time().map(t -> new ChartTime(t,
                item.kind() == Kind.OBSERVATION ? ChartTime.Purpose.OBSERVATION : ChartTime.Purpose.EVENT));
        if (item.kind() == Kind.OBSERVATION && (time.isEmpty() || item.place().isEmpty())) {
            throw new Refused(item.key() + ": an observation has a time and a place. Without a place"
                    + " it is a bookmark with a time, which holds no objects.");
        }
        SavedView view = view(item, time.isPresent() && item.place().isPresent(), notes);
        try {
            return new BookmarkLibrary.Draft(title, view, subject.map(List::of).orElse(List.of()),
                    subject, time, item.place(), note(item), values(lib, item, folderId));
        } catch (IllegalArgumentException invalid) {
            throw new Refused(item.key() + ": " + invalid.getMessage());
        }
    }

    private BookmarkLibrary.ObjectDraft objectDraft(Library lib, Item item, String title, String folderId,
                                                    List<String> notes) throws Refused {
        if (item.time().isPresent() || item.place().isPresent()) {
            throw new Refused(item.key() + ": an object has no time and no place of its own; it"
                    + " opens at its observation's");
        }
        if (item.wholeSky()) {
            throw new Refused(item.key() + ": an object has a view of its own, not the whole sky");
        }
        return new BookmarkLibrary.ObjectDraft(title, view(item, false, notes), subject(item),
                note(item), values(lib, item, folderId));
    }

    private static Optional<String> note(Item item) {
        return item.note().filter(n -> !n.isBlank());
    }

    private Optional<Subject> subject(Item item) throws Refused {
        if (item.subject().isEmpty()) {
            return Optional.empty();
        }
        Subject subject = item.subject().get();
        if (subject.kind() == Subject.Kind.BODY) {
            throw new Refused(item.key() + ": Solar System bodies are not supported in this version");
        }
        boolean held = catalogue.search(subject.id()).stream().anyMatch(c -> c.subject().equals(subject));
        if (!held) {
            throw new Refused(item.key() + ": the atlas has no " + subject.kind().token() + " "
                    + subject.id() + ". A subject is an identity from a lookup, not a name.");
        }
        return Optional.of(subject);
    }

    private static SavedView view(Item item, boolean timedAndPlaced, List<String> notes) throws Refused {
        if (item.wholeSky()) {
            if (!timedAndPlaced) {
                throw new Refused(item.key() + ": the whole sky is of a time and a place; give both");
            }
            return SavedView.wholeSkyView();
        }
        View asked = item.view().orElseThrow(() -> new Refused(item.key()
                + ": an entry has a view, a centre and a field"));
        double field = SavedView.FIELD_STEPS.stream().filter(step -> step >= asked.fieldDegrees())
                .min(Double::compare).orElse(180.0);
        if (field != asked.fieldDegrees()) {
            notes.add("field " + trim(asked.fieldDegrees()) + "\u00b0 stored as " + trim(field) + "\u00b0");
        }
        try {
            return new SavedView(asked.raDegrees(), asked.decDegrees(), field);
        } catch (IllegalArgumentException invalid) {
            throw new Refused(item.key() + ": " + invalid.getMessage());
        }
    }

    private static String trim(double value) {
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }

    /** Values for fields the entry's folder already has, by the field's name. */
    private static List<FieldValue> values(Library lib, Item item, String folderId) throws Refused {
        if (item.values().isEmpty()) {
            return List.of();
        }
        Map<String, FieldDefinition> reach = new HashMap<>();
        if (folderId != null) {
            for (Node.Folder f : lib.folderPath(folderId)) {
                f.fields().forEach(d -> reach.put(d.name().toLowerCase(Locale.ROOT), d));
            }
        }
        List<FieldValue> out = new ArrayList<>();
        for (Map.Entry<String, String> e : new java.util.TreeMap<>(item.values()).entrySet()) {
            FieldDefinition field = reach.get(e.getKey().strip().toLowerCase(Locale.ROOT));
            if (field == null) {
                throw new Refused(item.key() + ": its folder has no field named " + e.getKey()
                        + ". The owner defines fields in JUranometria; this version of the"
                        + " integration does not.");
            }
            if (!e.getValue().isBlank()) {
                out.add(new FieldValue(field.id(), e.getValue()));
            }
        }
        return out;
    }

    // ---------------------------------------------------- shared helpers

    private static IntegrationState on(IntegrationState state) throws Refused {
        if (!state.enabled()) {
            throw new Refused(offWords());
        }
        return state;
    }

    private Library available() throws Refused {
        return switch (library.state()) {
            case LibraryState.Available a -> a.library();
            case LibraryState.Newer n -> throw new Refused("the library was written by a newer"
                    + " JUranometria (bookmark format version " + n.version() + "); nothing was changed");
            case LibraryState.Unreadable u -> throw new Refused("the library cannot be read ("
                    + u.reason() + "); nothing was changed");
        };
    }

    /**
     * Settles a call that died halfway (section 8). If one of its entries
     * is in the library as the version it was to have, the call did save:
     * all its keys are written. If none is, it cannot be told whether the
     * call saved and the owner changed everything since, so nothing is
     * assumed: a key with no earlier record is marked interrupted, and is
     * neither made nor replaced until the owner says.
     */
    private IntegrationState settled(IntegrationState state, Library lib) throws IOException {
        if (state.pending().isEmpty()) {
            return state;
        }
        IntegrationState.Pending pending = state.pending().get();
        IntegrationState.Task task = state.tasks().get(pending.task());
        if (task == null) {
            IntegrationState cleared = state.withPending(Optional.empty());
            store.write(cleared);
            return cleared;
        }
        boolean saved = pending.items().values().stream()
                .anyMatch(i -> lib.version(i.id()).filter(i.wrote()::equals).isPresent());
        Map<String, IntegrationState.Item> all = new LinkedHashMap<>(task.items());
        pending.items().forEach((key, item) -> {
            if (saved) {
                all.put(key, item);
            } else if (!all.containsKey(key)) {
                all.put(key, new IntegrationState.Item(item.id(), ""));
            }
        });
        IntegrationState next = state.withTask(pending.task(), task.with(all))
                .withPending(Optional.empty());
        store.write(next);
        return next;
    }

    /** An identity that is a function of its parts: the same parts, the same identity. */
    static String derived(String... parts) {
        return UUID.nameUUIDFromBytes(String.join("\n", parts).getBytes(StandardCharsets.UTF_8))
                .toString();
    }
}
