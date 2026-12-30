package juranometria.bookmark;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * The library operations over an immutable tree, shared by every
 * implementation: each change builds the next library, asks the
 * implementation to keep it, and adopts it only once it is kept.
 */
abstract class TreeBookmarkLibrary implements BookmarkLibrary {

    private final Supplier<String> ids;
    private final List<Runnable> listeners = new ArrayList<>();
    protected LibraryState state;
    /** How deep in guarded changes the caller is; the outermost owns the guard. */
    private int depth;
    /** The library as changed so far inside {@link #inOne}, not yet kept. */
    private Library working;
    /** Whether listeners are owed an announcement once the guard is released. */
    private boolean announce;

    TreeBookmarkLibrary(Supplier<String> ids, LibraryState initial) {
        this.ids = ids;
        this.state = initial;
    }

    /** Keeps the next library; throws, leaving everything as it was, if it cannot. */
    protected abstract void keep(Library next) throws IOException;

    @Override
    public LibraryState state() {
        return state;
    }

    /** A change made under the guard. */
    @FunctionalInterface
    protected interface Guarded<T> {
        T run() throws IOException;
    }

    /**
     * Before the outermost change: take whatever keeps other writers out
     * and make {@link #state} what is kept now. Nothing, in memory.
     */
    protected void enter() throws IOException {
    }

    /** After the outermost change, whatever became of it: let other writers in. */
    protected void leave() {
    }

    /**
     * Runs one change under the guard (#783): the outermost call enters,
     * runs, leaves, and only then tells the listeners, so a listener never
     * runs while other writers are kept out.
     */
    protected final <T> T guarded(Guarded<T> change) throws IOException {
        boolean outermost = depth == 0;
        if (outermost) {
            enter();
        }
        depth++;
        try {
            return change.run();
        } finally {
            depth--;
            if (outermost) {
                try {
                    leave();
                } finally {
                    if (announce) {
                        announce = false;
                        changed();
                    }
                }
            }
        }
    }

    /** That the state is another now; said to the listeners when the guard is released. */
    protected final void stateChanged() {
        announce = true;
    }

    protected Library available() {
        if (working != null) {
            return working;
        }
        if (state instanceof LibraryState.Available a) {
            return a.library();
        }
        throw new IllegalStateException("the bookmark library cannot be changed now: " + state);
    }

    /** Adopts an edit of the library, its field values settled first (#753). */
    private void change(Library edited) throws IOException {
        Library settled = LibraryEdits.settle(available(), edited);
        if (working != null) {
            working = settled;
        } else {
            adopt(settled);
        }
    }

    protected void adopt(Library next) throws IOException {
        keep(next);
        state = new LibraryState.Available(next);
        stateChanged();
    }

    /** Refuses a change made from another version of an entry than the library has. */
    private void same(String id, String expected) throws StaleEdit {
        String current = available().version(id).orElseThrow(
                () -> new IllegalArgumentException("no record " + id + " in the library"));
        if (!current.equals(expected)) {
            throw new StaleEdit(id, current);
        }
    }

    private void fresh(String id) {
        Library library = available();
        if (library.find(id).isPresent() || library.object(id).isPresent() || ROOT.equals(id)
                || id.isBlank()) {
            throw new IllegalArgumentException("the library already has a record " + id);
        }
    }

    @Override
    public void inOne(Changes changes) throws IOException {
        guarded(() -> {
            if (working != null) {
                changes.make();
                return null;
            }
            Library before = available();
            working = before;
            Library after;
            try {
                changes.make();
                after = working;
            } finally {
                working = null;
            }
            if (!after.equals(before)) {
                adopt(after);
            }
            return null;
        });
    }

    @Override
    public void exclusively(Changes steps) throws IOException {
        guarded(() -> {
            steps.make();
            return null;
        });
    }

    @Override
    public void refresh() throws IOException {
        guarded(() -> null);
    }

    protected void changed() {
        for (Runnable listener : List.copyOf(listeners)) {
            listener.run();
        }
    }

    @Override
    public String add(String parentId, int position, Draft draft) throws IOException {
        String id = ids.get();
        addAs(id, parentId, position, draft);
        return id;
    }

    @Override
    public void addAs(String id, String parentId, int position, Draft draft) throws IOException {
        guarded(() -> {
            fresh(id);
            change(LibraryEdits.insert(available(), parentId, position, bookmark(id, draft)));
            return null;
        });
    }

    @Override
    public void update(String bookmarkId, Draft draft, String expected) throws IOException {
        guarded(() -> {
            same(bookmarkId, expected);
            change(LibraryEdits.replace(available(), bookmarkId, old -> {
                if (!(old instanceof Node.Bookmark was)) {
                    throw new IllegalArgumentException(bookmarkId + " is not a bookmark");
                }
                return bookmark(bookmarkId, draft).withObjects(was.objects());
            }));
            return null;
        });
    }

    @Override
    public void updateAndMove(String bookmarkId, Draft draft, String parentId, String expected)
            throws IOException {
        guarded(() -> {
            same(bookmarkId, expected);
            Library library = available();
            Library next = LibraryEdits.replace(library, bookmarkId, old -> {
                if (!(old instanceof Node.Bookmark was)) {
                    throw new IllegalArgumentException(bookmarkId + " is not a bookmark");
                }
                return bookmark(bookmarkId, draft).withObjects(was.objects());
            });
            if (!parentId.equals(parentOf(library, bookmarkId))) {
                next = LibraryEdits.move(next, bookmarkId, parentId, Integer.MAX_VALUE);
            }
            change(next);
            return null;
        });
    }

    @Override
    public void updateFolder(String folderId, String title, String parentId, List<FieldDraft> fields,
                             String expected) throws IOException {
        guarded(() -> {
            same(folderId, expected);
            folderEdited(folderId, title, parentId, fields);
            return null;
        });
    }

    private void folderEdited(String folderId, String title, String parentId, List<FieldDraft> fields)
            throws IOException {
        Library library = available();
        Set<String> names = new HashSet<>();
        Map<String, FieldDefinition> elsewhere = library.fields();
        if (library.find(folderId).orElse(null) instanceof Node.Folder own) {
            own.fields().forEach(d -> elsewhere.remove(d.id()));
        }
        List<FieldDefinition> defined = new ArrayList<>();
        for (FieldDraft f : fields) {
            if (!names.add(f.name().strip().toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("two fields named " + f.name().strip());
            }
            if (f.id().filter(elsewhere::containsKey).isPresent()) {
                throw new IllegalArgumentException("the field " + f.name() + " belongs to another folder");
            }
            defined.add(new FieldDefinition(f.id().orElseGet(ids), f.name().strip(), f.type()));
        }
        Library next = LibraryEdits.replace(library, folderId, old -> {
            if (!(old instanceof Node.Folder f)) {
                throw new IllegalArgumentException(folderId + " is not a folder");
            }
            return new Node.Folder(f.id(), title, defined, f.children());
        });
        if (!parentId.equals(parentOf(library, folderId))) {
            next = LibraryEdits.move(next, folderId, parentId, Integer.MAX_VALUE);
        }
        change(next);
    }

    /** The id of the folder holding an entry; the root's for a top-level one. */
    static String parentOf(Library library, String id) {
        return parentIn(library.root(), ROOT, id).orElseThrow(
                () -> new IllegalArgumentException("no record " + id + " in the library"));
    }

    private static java.util.Optional<String> parentIn(List<Node> nodes, String parent, String id) {
        for (Node n : nodes) {
            if (n.id().equals(id)) {
                return java.util.Optional.of(parent);
            }
            if (n instanceof Node.Folder f) {
                java.util.Optional<String> inner = parentIn(f.children(), f.id(), id);
                if (inner.isPresent()) {
                    return inner;
                }
            }
        }
        return java.util.Optional.empty();
    }

    @Override
    public String addFolder(String parentId, int position, String title) throws IOException {
        String id = ids.get();
        addFolderAs(id, parentId, position, title);
        return id;
    }

    @Override
    public void addFolderAs(String id, String parentId, int position, String title) throws IOException {
        guarded(() -> {
            fresh(id);
            change(LibraryEdits.insert(available(), parentId, position,
                    new Node.Folder(id, title, List.of(), List.of())));
            return null;
        });
    }

    @Override
    public void rename(String folderId, String title, String expected) throws IOException {
        guarded(() -> {
            same(folderId, expected);
            change(LibraryEdits.replace(available(), folderId, old -> {
                if (!(old instanceof Node.Folder f)) {
                    throw new IllegalArgumentException(folderId + " is not a folder");
                }
                return new Node.Folder(f.id(), title, f.fields(), f.children());
            }));
            return null;
        });
    }

    @Override
    public void move(String id, String newParentId, int position) throws IOException {
        guarded(() -> {
            change(LibraryEdits.move(available(), id, newParentId, position));
            return null;
        });
    }

    @Override
    public void remove(String id) throws IOException {
        guarded(() -> {
            Library library = available();
            if (library.find(id).orElse(null) instanceof Node.Folder) {
                throw new IllegalArgumentException("a folder is removed with removeFolder and a choice");
            }
            change(LibraryEdits.remove(library, id));
            return null;
        });
    }

    @Override
    public String addObject(String observationId, int position, ObjectDraft draft) throws IOException {
        String id = ids.get();
        addObjectAs(id, observationId, position, draft);
        return id;
    }

    @Override
    public void addObjectAs(String id, String observationId, int position, ObjectDraft draft)
            throws IOException {
        guarded(() -> {
            fresh(id);
            change(LibraryEdits.replace(available(), observationId, old -> {
                if (!(old instanceof Node.Bookmark b) || !b.canHoldObjects()) {
                    throw new IllegalArgumentException(
                            "only a bookmark with an observation time and a place holds objects");
                }
                List<ObservedObject> next = new ArrayList<>(b.objects());
                next.add(Math.max(0, Math.min(position, next.size())), object(id, draft));
                return b.withObjects(next);
            }));
            return null;
        });
    }

    @Override
    public void updateObject(String objectId, ObjectDraft draft, String expected) throws IOException {
        guarded(() -> {
            same(objectId, expected);
            objects(objectId, (list, at) -> list.set(at, object(objectId, draft)));
            return null;
        });
    }

    @Override
    public void moveObject(String objectId, int position) throws IOException {
        guarded(() -> {
            objects(objectId, (list, at) -> {
                ObservedObject moved = list.remove((int) at);
                list.add(Math.max(0, Math.min(position, list.size())), moved);
            });
            return null;
        });
    }

    @Override
    public void removeObject(String objectId) throws IOException {
        guarded(() -> {
            objects(objectId, (list, at) -> list.remove((int) at));
            return null;
        });
    }

    /** One change to the objects of the observation holding this object. */
    private void objects(String objectId, java.util.function.BiConsumer<List<ObservedObject>, Integer> edit)
            throws IOException {
        Library library = available();
        Library.Held held = library.object(objectId).orElseThrow(
                () -> new IllegalArgumentException("no object " + objectId + " in the library"));
        List<ObservedObject> next = new ArrayList<>(held.observation().objects());
        edit.accept(next, next.indexOf(held.object()));
        change(LibraryEdits.replace(library, held.observation().id(),
                old -> ((Node.Bookmark) old).withObjects(next)));
    }

    private static ObservedObject object(String id, ObjectDraft d) {
        return new ObservedObject(id, d.title(), d.view(), d.target(), d.note(), d.values());
    }

    @Override
    public void removeFolder(String folderId, Contents contents) throws IOException {
        guarded(() -> {
            change(LibraryEdits.removeFolder(available(), folderId, contents));
            return null;
        });
    }

    @Override
    public Runnable onChange(Runnable listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    private static Node.Bookmark bookmark(String id, Draft d) {
        return new Node.Bookmark(id, d.title(), d.view(), d.subjects(), d.primary(), d.time(),
                d.place(), d.note(), d.values());
    }
}
