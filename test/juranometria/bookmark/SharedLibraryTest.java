package juranometria.bookmark;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Two programs, one library (#783, built in #781;
 * docs/decisions/bookmark-integration.md, section 5).
 *
 * <p>The application and its local integration open the same document
 * through the same service. Until this sprint a library read its document
 * once and rewrote it whole from memory, so whichever program saved second
 * silently undid the first. Here two libraries on one folder stand for the
 * two programs - they share nothing but the folder, as two processes do -
 * and every case is the owner's ruling: both take the same lock, read
 * again under it, and a change made from an entry that has since changed
 * is caught before it is saved.
 */
class SharedLibraryTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-30T12:00:00Z"), ZoneOffset.UTC);

    @TempDir
    Path folder;

    private final AtomicInteger ids = new AtomicInteger();

    private static BookmarkLibrary.Draft draft(String title) {
        return new BookmarkLibrary.Draft(title, new SavedView(10, 20, 8), List.of(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());
    }

    private DocumentBookmarkLibrary open() {
        return DocumentBookmarkLibrary.open(folder, "7.6.0-test", () -> "id-" + ids.incrementAndGet(),
                CLOCK, (from, to) -> Files.move(from, to, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE));
    }

    private static Library library(BookmarkLibrary lib) {
        return assertInstanceOf(LibraryState.Available.class, lib.state()).library();
    }

    private static List<String> titles(BookmarkLibrary lib) {
        return library(lib).bookmarks().stream().map(Node.Bookmark::title).toList();
    }

    private String document() throws IOException {
        return Files.readString(folder.resolve("bookmarks.json"));
    }

    @Test
    void aChangeStartsFromTheDocumentAsItIsNotAsItWasRead() throws Exception {
        DocumentBookmarkLibrary app = open();
        app.add(BookmarkLibrary.ROOT, 0, draft("A"));
        DocumentBookmarkLibrary adapter = open();
        // The application has read the library; the adapter now writes.
        adapter.add(BookmarkLibrary.ROOT, Integer.MAX_VALUE, draft("from the adapter"));
        assertEquals(List.of("A"), titles(app), "the application has not looked yet");
        // The application's next change must not undo the adapter's.
        app.add(BookmarkLibrary.ROOT, Integer.MAX_VALUE, draft("B"));
        assertEquals(List.of("A", "from the adapter", "B"), titles(app),
                "it read the document again under the lock and applied its change to that");
        assertEquals(List.of("A", "from the adapter", "B"), titles(open()),
                "and that is what is kept");
    }

    @Test
    void refreshAdoptsAnotherProgramsChangeAndAnnouncesOnlyThen() throws Exception {
        DocumentBookmarkLibrary app = open();
        app.add(BookmarkLibrary.ROOT, 0, draft("A"));
        AtomicInteger heard = new AtomicInteger();
        app.onChange(heard::incrementAndGet);

        app.refresh();
        assertEquals(0, heard.get(), "nothing changed, so nothing is said");

        open().add(BookmarkLibrary.ROOT, 1, draft("B"));
        app.refresh();
        assertEquals(1, heard.get(), "one announcement for the other program's change");
        assertEquals(List.of("A", "B"), titles(app));
        String before = document();
        app.refresh();
        assertEquals(1, heard.get());
        assertEquals(before, document(), "a refresh never writes");
    }

    @Test
    void aStaleEditIsCaughtBeforeItIsSaved() throws Exception {
        DocumentBookmarkLibrary app = open();
        String id = app.add(BookmarkLibrary.ROOT, 0, draft("M 33"));
        // The owner opens the bookmark in a dialog: the version is noted.
        String opened = app.version(id);

        // Meanwhile the other program changes the same bookmark.
        DocumentBookmarkLibrary adapter = open();
        adapter.update(id, draft("M 33, time corrected"), adapter.version(id));
        String kept = document();

        BookmarkLibrary.StaleEdit stale = assertThrows(BookmarkLibrary.StaleEdit.class,
                () -> app.update(id, draft("M 33, my note"), opened),
                "the entry is not the one the dialog showed");
        assertEquals(id, stale.id());
        assertEquals(kept, document(), "nothing was saved");
        assertEquals(List.of("M 33, time corrected"), titles(app),
                "and the library now shows what is there");
        assertEquals(stale.current(), app.version(id),
                "the refusal names the version the entry has, for a save made knowingly");

        // Save mine anyway: against the version that is there.
        app.update(id, draft("M 33, my note"), stale.current());
        assertEquals(List.of("M 33, my note"), titles(open()));
    }

    @Test
    void everyKindOfUpdateNamesTheVersionItStartedFrom() throws Exception {
        DocumentBookmarkLibrary lib = open();
        String folderId = lib.addFolder(BookmarkLibrary.ROOT, 0, "Galaxies");
        String other = lib.addFolder(BookmarkLibrary.ROOT, 1, "Other");
        String bookmark = lib.add(folderId, 0, new BookmarkLibrary.Draft("M 31",
                new SavedView(10, 41, 4), List.of(), Optional.empty(),
                Optional.of(new ChartTime(Instant.parse("2026-12-29T19:00:00Z"),
                        ChartTime.Purpose.OBSERVATION)),
                Optional.of(new Place(59.9, 10.7)), Optional.empty()));
        String object = lib.addObject(bookmark, 0, new BookmarkLibrary.ObjectDraft("M 32",
                new SavedView(10.6, 40.8, 1), Optional.empty(), Optional.empty(), List.of()));
        String wrong = "0".repeat(64);
        String before = document();

        assertThrows(BookmarkLibrary.StaleEdit.class, () -> lib.update(bookmark, draft("x"), wrong));
        assertThrows(BookmarkLibrary.StaleEdit.class,
                () -> lib.updateAndMove(bookmark, draft("x"), other, wrong));
        assertThrows(BookmarkLibrary.StaleEdit.class,
                () -> lib.updateFolder(folderId, "x", BookmarkLibrary.ROOT, List.of(), wrong));
        assertThrows(BookmarkLibrary.StaleEdit.class, () -> lib.rename(folderId, "x", wrong));
        assertThrows(BookmarkLibrary.StaleEdit.class, () -> lib.updateObject(object,
                new BookmarkLibrary.ObjectDraft("x", new SavedView(1, 1, 1), Optional.empty(),
                        Optional.empty(), List.of()), wrong));
        assertEquals(before, document(), "none of them saved anything");
    }

    @Test
    void anEntrysVersionIsItsOwnContentAndNothingElse() throws Exception {
        DocumentBookmarkLibrary lib = open();
        String folderId = lib.addFolder(BookmarkLibrary.ROOT, 0, "Galaxies");
        String bookmark = lib.add(folderId, 0, new BookmarkLibrary.Draft("M 31",
                new SavedView(10, 41, 4), List.of(), Optional.empty(),
                Optional.of(new ChartTime(Instant.parse("2026-12-29T19:00:00Z"),
                        ChartTime.Purpose.OBSERVATION)),
                Optional.of(new Place(59.9, 10.7)), Optional.empty()));
        String folderVersion = lib.version(folderId);
        String bookmarkVersion = lib.version(bookmark);

        // What a folder holds is not the folder: adding to it, and moving
        // it, change no version.
        lib.add(folderId, 1, draft("M 33"));
        String outer = lib.addFolder(BookmarkLibrary.ROOT, 1, "Outer");
        lib.move(folderId, outer, 0);
        assertEquals(folderVersion, lib.version(folderId));
        assertEquals(bookmarkVersion, lib.version(bookmark));

        // An object inside an observation has a version of its own; the
        // observation's is unchanged by it, as an update keeps its objects.
        String object = lib.addObject(bookmark, 0, new BookmarkLibrary.ObjectDraft("M 32",
                new SavedView(10.6, 40.8, 1), Optional.empty(), Optional.empty(), List.of()));
        assertEquals(bookmarkVersion, lib.version(bookmark));
        assertNotEquals(bookmarkVersion, lib.version(object));

        // Its own content does.
        lib.rename(folderId, "Galaxies, near", folderVersion);
        assertNotEquals(folderVersion, lib.version(folderId));

        // And two programs reading one document compute the same value.
        assertEquals(lib.version(bookmark), open().version(bookmark));
        assertTrue(lib.version(bookmark).matches("[0-9a-f]{64}"));
        assertThrows(IllegalArgumentException.class, () -> lib.version("no-such-id"));
    }

    @Test
    void severalChangesAreKeptAsOneOrNotAtAll() throws Exception {
        DocumentBookmarkLibrary lib = open();
        lib.add(BookmarkLibrary.ROOT, 0, draft("A"));
        AtomicInteger heard = new AtomicInteger();
        lib.onChange(heard::incrementAndGet);
        List<String> documentsSeen = new ArrayList<>();
        String before = document();

        lib.inOne(() -> {
            String f = lib.addFolder(BookmarkLibrary.ROOT, Integer.MAX_VALUE, "Review");
            lib.add(f, 0, draft("B"));
            documentsSeen.add(document());
            lib.add(f, 1, draft("C"));
        });
        assertEquals(List.of(before), documentsSeen, "nothing is saved until the last change is made");
        assertEquals(1, heard.get(), "one announcement for the whole");
        assertEquals(List.of("A", "B", "C"), titles(open()));

        // One of several fails: none is kept.
        String kept = document();
        assertThrows(IllegalArgumentException.class, () -> lib.inOne(() -> {
            lib.add(BookmarkLibrary.ROOT, Integer.MAX_VALUE, draft("D"));
            lib.move("no-such-id", BookmarkLibrary.ROOT, 0);
        }));
        assertEquals(kept, document());
        assertEquals(List.of("A", "B", "C"), titles(lib), "and the library is as it was");
        assertEquals(1, heard.get());
    }

    @Test
    void changesThatChangeNothingSaveNothing() throws Exception {
        DocumentBookmarkLibrary lib = open();
        String id = lib.add(BookmarkLibrary.ROOT, 0, draft("A"));
        Path document = folder.resolve("bookmarks.json");
        Files.setLastModifiedTime(document, java.nio.file.attribute.FileTime.from(
                Instant.parse("2026-01-01T00:00:00Z")));
        AtomicInteger heard = new AtomicInteger();
        lib.onChange(heard::incrementAndGet);

        // A retry that finds everything as it should be: the same content
        // again, inside one batch.
        lib.inOne(() -> lib.update(id, draft("A"), lib.version(id)));
        lib.inOne(() -> {
        });

        assertEquals(Instant.parse("2026-01-01T00:00:00Z"),
                Files.getLastModifiedTime(document).toInstant(),
                "the document was not written again");
        assertEquals(0, heard.get());
    }

    @Test
    void anEntryCanBeAddedUnderAnIdentityTheCallerGivesButOnlyOnce() throws Exception {
        DocumentBookmarkLibrary lib = open();
        lib.addFolderAs("task-folder", BookmarkLibrary.ROOT, 0, "Review");
        lib.addAs("derived-1", "task-folder", 0, new BookmarkLibrary.Draft("M 31",
                new SavedView(10, 41, 4), List.of(), Optional.empty(),
                Optional.of(new ChartTime(Instant.parse("2026-12-29T19:00:00Z"),
                        ChartTime.Purpose.OBSERVATION)),
                Optional.of(new Place(59.9, 10.7)), Optional.empty()));
        lib.addObjectAs("derived-2", "derived-1", 0, new BookmarkLibrary.ObjectDraft("M 32",
                new SavedView(10.6, 40.8, 1), Optional.empty(), Optional.empty(), List.of()));
        assertTrue(library(lib).find("derived-1").isPresent());
        assertTrue(library(lib).object("derived-2").isPresent());

        String before = document();
        // The same item sent again names the same entry: it cannot be
        // added twice, wherever the first one now is.
        lib.move("derived-1", BookmarkLibrary.ROOT, 0);
        String moved = document();
        assertThrows(IllegalArgumentException.class,
                () -> lib.addAs("derived-1", "task-folder", 0, draft("again")));
        assertThrows(IllegalArgumentException.class,
                () -> lib.addFolderAs("task-folder", BookmarkLibrary.ROOT, 0, "again"));
        assertThrows(IllegalArgumentException.class,
                () -> lib.addAs("derived-2", "task-folder", 0, draft("an object's identity")));
        assertThrows(IllegalArgumentException.class,
                () -> lib.addFolderAs(BookmarkLibrary.ROOT, BookmarkLibrary.ROOT, 0, "root"));
        assertNotEquals(before, moved);
        assertEquals(moved, document());
    }

    @Test
    void aChangeWaitsForTheOtherWriterAndIsRefusedIfItDoesNotCome() throws Exception {
        DocumentBookmarkLibrary lib = open();
        lib.add(BookmarkLibrary.ROOT, 0, draft("A"));
        String before = document();
        lib.lockWaitMillis = 200;

        // Another program holds the lock: a channel of its own on the file.
        try (FileChannel other = FileChannel.open(folder.resolve("bookmarks.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
            AtomicReference<FileLock> held = new AtomicReference<>();
            CountDownLatch locked = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            Thread holder = new Thread(() -> {
                try {
                    held.set(other.lock());
                    locked.countDown();
                    release.await(10, TimeUnit.SECONDS);
                    held.get().release();
                } catch (IOException | InterruptedException ignored) {
                    locked.countDown();
                }
            });
            holder.start();
            assertTrue(locked.await(5, TimeUnit.SECONDS));

            IOException busy = assertThrows(IOException.class,
                    () -> lib.add(BookmarkLibrary.ROOT, 1, draft("B")));
            assertTrue(busy.getMessage().contains("in use"), busy.getMessage());
            assertEquals(before, document(), "nothing was changed");
            assertEquals(List.of("A"), titles(lib));

            release.countDown();
            holder.join(5_000);
        }
        // Released, the same change goes through.
        lib.add(BookmarkLibrary.ROOT, 1, draft("B"));
        assertEquals(List.of("A", "B"), titles(open()));
    }

    @Test
    void aStartDeletesNothingAndTwoWritersNeverShareATemporaryFile() throws Exception {
        DocumentBookmarkLibrary first = open();
        first.add(BookmarkLibrary.ROOT, 0, draft("A"));
        // A second program's write in progress, as a file of its own name.
        Path inProgress = folder.resolve("bookmarks.json.part-another-writer");
        Files.writeString(inProgress, "{ half a docu");
        open();
        assertTrue(Files.exists(inProgress), "opening the library deletes nothing");
        try (var left = Files.list(folder)) {
            assertFalse(left.anyMatch(f -> f.getFileName().toString().equals("bookmarks.json.part")),
                    "and no writer uses the one shared name");
        }
    }

    @Test
    void aDocumentThatBecameNewerOrUnreadableIsNeverWrittenOver() throws Exception {
        DocumentBookmarkLibrary lib = open();
        String id = lib.add(BookmarkLibrary.ROOT, 0, draft("A"));

        // A newer JUranometria writes the document while this one is open.
        String newer = document().replaceFirst("\"version\": \\d+", "\"version\": 99");
        assertNotEquals(document(), newer, "the fixture did change the version");
        Files.writeString(folder.resolve("bookmarks.json"), newer);

        assertThrows(IllegalStateException.class,
                () -> lib.add(BookmarkLibrary.ROOT, 1, draft("B")),
                "read under the lock, the document is newer: the change is refused");
        assertEquals(newer, document(), "and the newer document is untouched");
        assertInstanceOf(LibraryState.Newer.class, lib.state());
        assertThrows(IllegalStateException.class, () -> lib.update(id, draft("x"), "anything"));
        assertThrows(IllegalStateException.class,
                () -> lib.restoreFrom(folder.resolve("bookmarks.json.bak")),
                "a restore decides on the document as read now, not on what was held");
        assertEquals(newer, document());

        // The same for one that became unreadable.
        Files.writeString(folder.resolve("bookmarks.json"), "{ not a library");
        assertThrows(IllegalStateException.class,
                () -> lib.add(BookmarkLibrary.ROOT, 1, draft("B")));
        assertEquals("{ not a library", document());
        assertInstanceOf(LibraryState.Unreadable.class, lib.state());
    }

    @Test
    void aRestoreKeepsTheDocumentAnotherProgramJustSaved() throws Exception {
        DocumentBookmarkLibrary app = open();
        app.add(BookmarkLibrary.ROOT, 0, draft("A"));
        Path export = folder.resolve("export.json");
        app.exportTo(export);

        DocumentBookmarkLibrary adapter = open();
        adapter.add(BookmarkLibrary.ROOT, 1, draft("from the adapter"));
        String withAdapters = document();

        // The application, which has not looked since, restores.
        Path kept = app.restoreFrom(export);
        assertEquals(withAdapters, Files.readString(kept),
                "what is kept beside the library is the document as it was on disk");
        assertEquals(List.of("A"), titles(app));

        // And the adapter's next change starts from the restored library.
        adapter.add(BookmarkLibrary.ROOT, 1, draft("after the restore"));
        assertEquals(List.of("A", "after the restore"), titles(open()));
    }

    @Test
    void anExportHoldsWhatAnotherProgramWroteAMomentBefore() throws Exception {
        DocumentBookmarkLibrary app = open();
        app.add(BookmarkLibrary.ROOT, 0, draft("A"));
        open().add(BookmarkLibrary.ROOT, 1, draft("from the adapter"));
        Path export = folder.resolve("export.json");
        app.exportTo(export);
        assertEquals(document(), Files.readString(export));
    }

    @Test
    void aRecoveryLooksAgainBeforeItReplacesAnything() throws Exception {
        DocumentBookmarkLibrary first = open();
        first.add(BookmarkLibrary.ROOT, 0, draft("A"));
        first.add(BookmarkLibrary.ROOT, 1, draft("B"));
        String good = document();
        Files.writeString(folder.resolve("bookmarks.json"), "{ damaged");

        DocumentBookmarkLibrary app = open();
        LibraryState.BackupOffer offered = assertInstanceOf(LibraryState.Unreadable.class,
                app.state()).backup().orElseThrow();

        // Somebody else puts the document right before the reader answers.
        Files.writeString(folder.resolve("bookmarks.json"), good);
        app.recoverFromBackup(offered);
        assertEquals(good, document(), "usable by then: nothing is replaced");
        assertEquals(List.of("A", "B"), titles(app), "and it is adopted");
        try (var left = Files.list(folder)) {
            assertFalse(left.anyMatch(f -> f.getFileName().toString().startsWith("bookmarks-unreadable-")),
                    "no damaged copy is made of a document that is not damaged");
        }

        // The backup is not the one that was offered: refused, with the new offer.
        Files.writeString(folder.resolve("bookmarks.json"), "{ damaged again");
        DocumentBookmarkLibrary again = open();
        LibraryState.BackupOffer shown = assertInstanceOf(LibraryState.Unreadable.class,
                again.state()).backup().orElseThrow();
        LibraryState.BackupOffer stale = new LibraryState.BackupOffer(shown.bookmarks() + 5,
                shown.folders(), shown.written());
        IOException refused = assertThrows(IOException.class, () -> again.recoverFromBackup(stale));
        assertTrue(refused.getMessage().contains("no longer the one"), refused.getMessage());
        assertEquals("{ damaged again", document(), "nothing was replaced");
        assertEquals(shown, assertInstanceOf(LibraryState.Unreadable.class, again.state())
                .backup().orElseThrow(), "the state carries the offer as it now is");

        again.recoverFromBackup(shown);
        assertFalse(titles(open()).isEmpty());
    }

    @Test
    void listenersHearOnlyAfterTheLockIsReleased() throws Exception {
        DocumentBookmarkLibrary lib = open();
        lib.add(BookmarkLibrary.ROOT, 0, draft("A"));
        DocumentBookmarkLibrary other = open();
        other.lockWaitMillis = 200;
        List<String> heard = new ArrayList<>();
        lib.onChange(() -> {
            try {
                // A listener that makes the other program write: possible
                // only if this library no longer holds the lock.
                other.add(BookmarkLibrary.ROOT, Integer.MAX_VALUE, draft("from a listener"));
                heard.add("written");
            } catch (IOException refused) {
                heard.add("refused: " + refused.getMessage());
            }
        });
        lib.add(BookmarkLibrary.ROOT, 1, draft("B"));
        assertEquals(List.of("written"), heard);
    }
}
