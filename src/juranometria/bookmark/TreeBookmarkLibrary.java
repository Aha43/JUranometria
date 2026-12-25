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

    protected Library available() {
        if (state instanceof LibraryState.Available a) {
            return a.library();
        }
        throw new IllegalStateException("the bookmark library cannot be changed now: " + state);
    }

    /** Adopts an edit of the library, its field values settled first (#753). */
    private void change(Library edited) throws IOException {
        adopt(LibraryEdits.settle(available(), edited));
    }

    protected void adopt(Library next) throws IOException {
        keep(next);
        state = new LibraryState.Available(next);
        changed();
    }

    protected void changed() {
        for (Runnable listener : List.copyOf(listeners)) {
            listener.run();
        }
    }

    @Override
    public String add(String parentId, int position, Draft draft) throws IOException {
        String id = ids.get();
        change(LibraryEdits.insert(available(), parentId, position, bookmark(id, draft)));
        return id;
    }

    @Override
    public void update(String bookmarkId, Draft draft) throws IOException {
        change(LibraryEdits.replace(available(), bookmarkId, old -> {
            if (!(old instanceof Node.Bookmark was)) {
                throw new IllegalArgumentException(bookmarkId + " is not a bookmark");
            }
            return bookmark(bookmarkId, draft).withObjects(was.objects());
        }));
    }

    @Override
    public void updateAndMove(String bookmarkId, Draft draft, String parentId) throws IOException {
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
    }

    @Override
    public void updateFolder(String folderId, String title, String parentId, List<FieldDraft> fields)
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
        change(LibraryEdits.insert(available(), parentId, position,
                new Node.Folder(id, title, List.of(), List.of())));
        return id;
    }

    @Override
    public void rename(String folderId, String title) throws IOException {
        change(LibraryEdits.replace(available(), folderId, old -> {
            if (!(old instanceof Node.Folder f)) {
                throw new IllegalArgumentException(folderId + " is not a folder");
            }
            return new Node.Folder(f.id(), title, f.fields(), f.children());
        }));
    }

    @Override
    public void move(String id, String newParentId, int position) throws IOException {
        change(LibraryEdits.move(available(), id, newParentId, position));
    }

    @Override
    public void remove(String id) throws IOException {
        Library library = available();
        if (library.find(id).orElse(null) instanceof Node.Folder) {
            throw new IllegalArgumentException("a folder is removed with removeFolder and a choice");
        }
        change(LibraryEdits.remove(library, id));
    }

    @Override
    public String addObject(String observationId, int position, ObjectDraft draft) throws IOException {
        String id = ids.get();
        change(LibraryEdits.replace(available(), observationId, old -> {
            if (!(old instanceof Node.Bookmark b) || !b.canHoldObjects()) {
                throw new IllegalArgumentException(
                        "only a bookmark with an observation time and a place holds objects");
            }
            List<ObservedObject> next = new ArrayList<>(b.objects());
            next.add(Math.max(0, Math.min(position, next.size())), object(id, draft));
            return b.withObjects(next);
        }));
        return id;
    }

    @Override
    public void updateObject(String objectId, ObjectDraft draft) throws IOException {
        objects(objectId, (list, at) -> list.set(at, object(objectId, draft)));
    }

    @Override
    public void moveObject(String objectId, int position) throws IOException {
        objects(objectId, (list, at) -> {
            ObservedObject moved = list.remove((int) at);
            list.add(Math.max(0, Math.min(position, list.size())), moved);
        });
    }

    @Override
    public void removeObject(String objectId) throws IOException {
        objects(objectId, (list, at) -> list.remove((int) at));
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
        change(LibraryEdits.removeFolder(available(), folderId, contents));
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
