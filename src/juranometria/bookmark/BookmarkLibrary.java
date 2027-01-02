package juranometria.bookmark;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

/**
 * The bookmark library, as every consumer sees it (#497 ruling 7): the
 * add dialog, the Bookmarks tab, the opener, export and restore all use
 * these bookmark-domain operations and nothing else. Where and how the
 * library is kept - the local document today - is hidden behind this
 * interface; nothing outside it sees a path inside the library's folder,
 * a JSON value or a file.
 *
 * <p>Every change is whole: it is kept before the method returns, or it
 * fails with an {@link IOException} and the library is as it was. A change
 * asked of a library that is not {@link LibraryState.Available} is
 * refused with an {@link IllegalStateException}.
 *
 * <p><b>Two programs, one library (#783).</b> The application and its
 * local integration share a library through this service. Every change
 * takes the library's lock, reads the document as it then is, checks and
 * applies itself to that, and keeps the result atomically; listeners hear
 * of it once the lock is released. So a change never starts from a stale
 * document. To replace an entry's content a caller must also name the
 * {@linkplain Library#version(String) version} of the entry it started
 * from: if the entry has another by then, the change is refused with a
 * {@link StaleEdit} and nothing is kept. A build before 7.6.0 does none of
 * this, and must not run beside one that does.
 */
public interface BookmarkLibrary {

    /** The id of the permanent root folder, *Bookmarks* / *Bokmerker*. */
    String ROOT = "root";

    /** What the library can offer now. */
    LibraryState state();

    /**
     * The version an entry has now ({@link Library#version(String)}): what
     * an editor notes when it opens the entry, and names when it saves.
     *
     * @throws IllegalArgumentException if the library has no such record
     * @throws IllegalStateException if the library is not available
     */
    default String version(String id) {
        if (state() instanceof LibraryState.Available a) {
            return a.library().version(id).orElseThrow(
                    () -> new IllegalArgumentException("no record " + id + " in the library"));
        }
        throw new IllegalStateException("the bookmark library cannot be read now: " + state());
    }

    /** Adds a bookmark into a folder (or the root) at a position; returns its id. */
    String add(String parentId, int position, Draft draft) throws IOException;

    /**
     * Replaces a bookmark's content; its place in the tree is unchanged, and
     * so are the objects it holds.
     *
     * @param expected the version of the bookmark the draft was made from
     * @throws StaleEdit if the bookmark has another version now
     * @throws IllegalArgumentException if it holds objects and the draft has
     *     no observation time or no place
     */
    void update(String bookmarkId, Draft draft, String expected) throws IOException;

    /**
     * Replaces a bookmark's content and, if the folder differs, moves it to
     * the end of that folder - as one change: both are kept, or neither is.
     */
    void updateAndMove(String bookmarkId, Draft draft, String parentId, String expected) throws IOException;

    /**
     * Sets a folder's name and fields and, if the parent differs, moves it
     * to the end of that folder - as one change: all are kept, or none is.
     * Values in the bookmarks inside are never removed by it.
     *
     * @param expected the version of the folder the edit was made from
     * @throws StaleEdit if the folder has another version now
     * @throws IllegalArgumentException for a repeated field name, or a
     *     field another folder defines
     */
    void updateFolder(String folderId, String title, String parentId, java.util.List<FieldDraft> fields,
                      String expected) throws IOException;

    /**
     * A folder's field as the folder editor produces it: one that keeps
     * its identity, or a new one the library gives an identity.
     */
    record FieldDraft(Optional<String> id, String name, String type) {
    }

    /** Adds a folder; returns its id. */
    String addFolder(String parentId, int position, String title) throws IOException;

    /** Renames a folder; refused with a {@link StaleEdit} if it is not the version named. */
    void rename(String folderId, String title, String expected) throws IOException;

    /**
     * Adds a bookmark, a folder or an object under an identity the caller
     * gives (#783). The integration derives an entry's identity from its
     * task and the caller's own key, so the same item sent twice names the
     * same entry and a retry can never add a second.
     *
     * @throws IllegalArgumentException if the library already has a record
     *     with that id, anywhere
     */
    void addAs(String id, String parentId, int position, Draft draft) throws IOException;

    /** As {@link #addAs(String, String, int, Draft)}, for a folder. */
    void addFolderAs(String id, String parentId, int position, String title) throws IOException;

    /** As {@link #addAs(String, String, int, Draft)}, for an object inside an observation. */
    void addObjectAs(String id, String observationId, int position, ObjectDraft draft) throws IOException;

    /**
     * Several changes as one (#783): the changes the body makes through
     * this library are checked and applied to one reading of the document
     * and kept by one save, all of them or - if any fails - none, with one
     * announcement. A body that changes nothing saves nothing, so a retry
     * that finds everything as it should be does not touch the document.
     */
    void inOne(Changes changes) throws IOException;

    /**
     * Holds the library's lock across several steps (#783): the document
     * is read once as the body begins, each change inside is kept as it is
     * made, and no other program writes until the body ends. For a caller
     * that keeps a record of its own beside the library and must save it
     * before and after a change without anybody writing in between.
     */
    void exclusively(Changes steps) throws IOException;

    /** The body of {@link #inOne(Changes)} and of {@link #exclusively(Changes)}. */
    @FunctionalInterface
    interface Changes {
        void make() throws IOException;
    }

    /**
     * Reads the document again and adopts it if another program changed
     * it; listeners hear only if something did (#783).
     */
    void refresh() throws IOException;

    /**
     * An entry was changed after the caller read it: nothing was kept.
     * {@link #current()} is the entry's version now, for a caller that
     * decides to replace it knowingly.
     */
    final class StaleEdit extends IOException {
        private static final long serialVersionUID = 1L;
        private final String id;
        private final String current;

        public StaleEdit(String id, String current) {
            super("the record " + id + " was changed after it was read; nothing was saved");
            this.id = id;
            this.current = current;
        }

        /** The entry that was changed. */
        public String id() {
            return id;
        }

        /** Its version now. */
        public String current() {
            return current;
        }
    }

    /**
     * Moves a bookmark, folder or kept record to a new parent and position.
     * Only membership and order change; content never does.
     */
    void move(String id, String newParentId, int position) throws IOException;

    /**
     * Adds an object inside an observation (#765), at a position among its
     * objects; returns its id. The library becomes format 3 with the first.
     *
     * @throws IllegalArgumentException if the bookmark has no observation
     *     time or no place
     */
    String addObject(String observationId, int position, ObjectDraft draft) throws IOException;

    /**
     * Replaces an object's content; its observation and its place among
     * the objects are unchanged. Refused with a {@link StaleEdit} if the
     * object is not the version named.
     */
    void updateObject(String objectId, ObjectDraft draft, String expected) throws IOException;

    /** Moves an object to a position among the objects of its own observation. */
    void moveObject(String objectId, int position) throws IOException;

    /** Removes one object from its observation. */
    void removeObject(String objectId) throws IOException;

    /** An object's content, as its editor produces it. */
    record ObjectDraft(String title, SavedView view, Optional<Subject> target, Optional<String> note,
                       java.util.List<FieldValue> values) {
        public ObjectDraft {
            values = java.util.List.copyOf(values);
        }
    }

    /** Removes a bookmark, with the objects it holds, or a kept record. */
    void remove(String id) throws IOException;

    /** How a folder's removal treats what it holds (#497 ruling 5). */
    enum Contents {
        /** Its contents move to its parent, in their order, where it stood. */
        KEEP,
        /** Its contents are deleted with it - only on the reader's explicit choice. */
        DELETE
    }

    /** Removes a folder, keeping or deleting its contents as chosen. */
    void removeFolder(String folderId, Contents contents) throws IOException;

    /** Writes the whole library, records needing attention included, to a chosen file. */
    void exportTo(Path destination) throws IOException;

    /** Reads a candidate restore without touching the library. */
    RestoreSummary inspect(Path source) throws IOException;

    /**
     * Replaces the library with a validated source, keeping the current
     * library first so the restore can be undone; returns where it was kept.
     */
    Path restoreFrom(Path source) throws IOException;

    /**
     * Replaces an unreadable document with the backup that was offered,
     * keeping the damaged one. The document is read again first (#783):
     * if it is usable by then, somebody recovered it already and nothing
     * is replaced; if the backup is no longer the one offered, the
     * recovery is refused with an {@link IOException}, and
     * {@link #state()} carries the new offer.
     */
    void recoverFromBackup(LibraryState.BackupOffer offered) throws IOException;

    /** Listens for every change of state. */
    Runnable onChange(Runnable listener);

    /**
     * A bookmark's content, as the add and edit surfaces produce it. An
     * update replaces the content whole, the field values included.
     */
    record Draft(String title, SavedView view, java.util.List<Subject> subjects,
                 Optional<Subject> primary, Optional<ChartTime> time, Optional<Place> place,
                 Optional<String> note, java.util.List<FieldValue> values) {
        public Draft {
            subjects = java.util.List.copyOf(subjects);
            values = java.util.List.copyOf(values);
        }

        /** A draft without field values. */
        public Draft(String title, SavedView view, java.util.List<Subject> subjects,
                     Optional<Subject> primary, Optional<ChartTime> time, Optional<Place> place,
                     Optional<String> note) {
            this(title, view, subjects, primary, time, place, note, java.util.List.of());
        }
    }

    /** What a restore source holds, or why it cannot be restored. */
    sealed interface RestoreSummary {
        /** A usable library. */
        record Restorable(int bookmarks, int folders, int needingAttention, String writtenBy)
                implements RestoreSummary {
        }

        /** Not restorable; the library is untouched. */
        record Refused(String reason) implements RestoreSummary {
        }
    }
}
