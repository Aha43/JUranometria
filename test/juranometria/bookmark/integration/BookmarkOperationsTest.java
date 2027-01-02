package juranometria.bookmark.integration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.ChartTime;
import juranometria.bookmark.DocumentBookmarkLibrary;
import juranometria.bookmark.Library;
import juranometria.bookmark.LibraryState;
import juranometria.bookmark.Node;
import juranometria.bookmark.Place;
import juranometria.bookmark.SavedView;
import juranometria.bookmark.Subject;
import juranometria.bookmark.integration.BookmarkOperations.Answer;
import juranometria.bookmark.integration.BookmarkOperations.Candidate;
import juranometria.bookmark.integration.BookmarkOperations.Item;
import juranometria.bookmark.integration.BookmarkOperations.Kind;
import juranometria.bookmark.integration.BookmarkOperations.Outcome;
import juranometria.bookmark.integration.BookmarkOperations.Refused;
import juranometria.bookmark.integration.BookmarkOperations.Result;
import juranometria.bookmark.integration.BookmarkOperations.View;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The bookmark operations (#783, built in #781;
 * docs/decisions/bookmark-integration.md, sections 7 to 9), on a real
 * document in a temporary folder.
 *
 * <p>Two things here are not the operations' own. {@link #owner} is a
 * second library on the same folder: the application, in which the owner
 * edits, moves and deletes. And {@link #restart} throws the operations
 * and their library away and makes new ones from nothing but the folder,
 * as a killed and restarted adapter does. Whatever survives a restart
 * here survives because it is on disk.
 */
class BookmarkOperationsTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-30T10:14:02Z"), ZoneOffset.UTC);
    private static final Instant NIGHT = Instant.parse("2026-12-29T19:42:10Z");
    private static final Place SITE = new Place(59.91, 10.75);

    private static final Subject M33 = new Subject(Subject.Kind.DEEP_SKY, "NGC 598");
    private static final Subject M31 = new Subject(Subject.Kind.DEEP_SKY, "NGC 224");
    private static final Subject M81 = new Subject(Subject.Kind.DEEP_SKY, "NGC 3031");
    private static final Subject GHOST = new Subject(Subject.Kind.DEEP_SKY, "NGC 3242");

    /** A catalogue of four things, searched as the atlas searches: by designation and by name. */
    private static final BookmarkOperations.Catalogue ATLAS = query -> {
        List<Candidate> all = List.of(
                new Candidate("M 33", M33, 23.4620, 30.6602, List.of("M 33", "NGC 598"),
                        "M 33 \u00b7 Triangulum Galaxy region"),
                new Candidate("M 31", M31, 10.6848, 41.2691, List.of("M 31", "NGC 224"),
                        "M 31 \u00b7 Andromeda Galaxy region"),
                new Candidate("M 81", M81, 148.8882, 69.0653, List.of("M 81", "NGC 3031"),
                        "M 81 \u00b7 Bode's Galaxy region"),
                new Candidate("NGC 3242", GHOST, 156.192, -18.6422, List.of("NGC 3242"),
                        "NGC 3242 \u00b7 Jupiter's Ghost Nebula region"));
        String q = query.toLowerCase().replace(" ", "");
        return all.stream().filter(c -> c.designations().stream()
                .anyMatch(d -> d.toLowerCase().replace(" ", "").startsWith(q))
                || c.described().toLowerCase().replace(" ", "").contains(q)).toList();
    };

    @TempDir
    Path folder;

    private final AtomicInteger ids = new AtomicInteger();
    private BookmarkOperations operations;

    @BeforeEach
    void start() throws IOException {
        // The owner turns the integration on, in the application.
        IntegrationStore.inFolder(folder).write(IntegrationState.initial().withEnabled(true));
        restart();
    }

    /** A new adapter: nothing carried over but what is in the folder. */
    private void restart() {
        operations = new BookmarkOperations(open(), IntegrationStore.inFolder(folder), ATLAS, CLOCK,
                "7.6.0-test");
    }

    private DocumentBookmarkLibrary open() {
        return DocumentBookmarkLibrary.open(folder, "7.6.0-test");
    }

    /** The application: a library of its own on the same folder. */
    private DocumentBookmarkLibrary owner() {
        return open();
    }

    private Library library() {
        return assertInstanceOf(LibraryState.Available.class, open().state()).library();
    }

    private String document() throws IOException {
        return Files.readString(folder.resolve("bookmarks.json"));
    }

    private static Item observation(String key, String title, Subject subject, double ra, double dec) {
        return new Item(key, Kind.OBSERVATION, Optional.empty(), title, Optional.of(subject),
                Optional.of(new View(ra, dec, 2)), false, Optional.of(NIGHT), Optional.of(SITE),
                Optional.of("40 \u00d7 120 s, L."), Map.of(), Optional.empty(), false);
    }

    private static Item target(String key, String in, String title, Subject subject) {
        return new Item(key, Kind.BOOKMARK, Optional.ofNullable(in), title, Optional.of(subject),
                Optional.of(new View(148.8882, 69.0653, 2)), false, Optional.empty(), Optional.empty(),
                Optional.of("After 21:00."), Map.of(), Optional.empty(), false);
    }

    private static Item folderItem(String key, String title) {
        return new Item(key, Kind.FOLDER, Optional.empty(), title, Optional.empty(), Optional.empty(),
                false, Optional.empty(), Optional.empty(), Optional.empty(), Map.of(), Optional.empty(), false);
    }

    private static Item with(Item item, Instant time) {
        return new Item(item.key(), item.kind(), item.in(), item.title(), item.subject(), item.view(),
                item.wholeSky(), Optional.of(time), item.place(), item.note(), item.values(),
                item.replace(), item.makeAgain());
    }

    /** Replace the owner's edit, the one read as this version. */
    private static Item replacing(Item item, String version) {
        return new Item(item.key(), item.kind(), item.in(), item.title(), item.subject(), item.view(),
                item.wholeSky(), item.time(), item.place(), item.note(), item.values(),
                Optional.of(version), item.makeAgain());
    }

    /** Make again what the owner deleted. */
    private static Item again(Item item) {
        return new Item(item.key(), item.kind(), item.in(), item.title(), item.subject(), item.view(),
                item.wholeSky(), item.time(), item.place(), item.note(), item.values(), item.replace(),
                true);
    }

    /** The version of an entry as a read gives it, which is what a caller has to replace with. */
    private String read(String title) throws Exception {
        return operations.read(Optional.empty()).stream().filter(e -> e.title().equals(title))
                .findFirst().orElseThrow().version().orElseThrow();
    }

    private static List<Outcome> outcomes(List<Result> results) {
        return results.stream().map(Result::outcome).toList();
    }

    private List<Item> theImport() {
        return List.of(observation("2026-12-29/M33", "M 33", M33, 23.4620, 30.6602),
                observation("2026-12-29/M31", "M 31", M31, 10.6848, 41.2691),
                observation("2026-12-29/M81", "M 81", M81, 148.8882, 69.0653));
    }

    // ------------------------------------------------ the acceptance case

    @Test
    void anImportRetriedAfterARestartPreservesTheOwnersEditMoveAndDeletion() throws Exception {
        // 1. The import.
        String task = operations.openTask("captures/2026-12-29", "Captures 2026-12-29", false).task();
        List<Result> first = operations.put(task, theImport());
        assertEquals(List.of(Outcome.CREATED, Outcome.CREATED, Outcome.CREATED), outcomes(first));
        String m33 = first.get(0).id();
        String m31 = first.get(1).id();
        String m81 = first.get(2).id();

        // 2. In the application the owner corrects M 33's time, moves
        //    M 31 into a folder of their own, and deletes M 81.
        DocumentBookmarkLibrary app = owner();
        Node.Bookmark was = (Node.Bookmark) library().find(m33).orElseThrow();
        app.update(m33, new BookmarkLibrary.Draft(was.title(), was.view(), was.subjects(), was.primary(),
                Optional.of(new ChartTime(Instant.parse("2026-12-29T20:42:10Z"),
                        ChartTime.Purpose.OBSERVATION)), was.place(), was.note()), app.version(m33));
        String galaxies = app.addFolder(BookmarkLibrary.ROOT, 0, "Galaxies");
        app.move(m31, galaxies, 0);
        app.remove(m81);
        String asTheOwnerLeftIt = document();
        Path file = folder.resolve("bookmarks.json");
        Files.setLastModifiedTime(file, FileTime.from(Instant.parse("2026-12-30T11:00:00Z")));

        // 3. The adapter is killed and started again.
        restart();

        // 4. The same import again, to the same task key.
        BookmarkOperations.Opened again = operations.openTask("captures/2026-12-29",
                "Captures 2026-12-29", false);
        assertEquals(task, again.task(), "the task is found by its key");
        assertFalse(again.made());
        List<Result> retry = operations.put(again.task(), theImport());
        assertEquals(List.of(Outcome.YOURS, Outcome.ACCEPTED, Outcome.REMOVED), outcomes(retry));
        assertEquals(List.of(m33, m31, m81), retry.stream().map(Result::id).toList(),
                "the same keys are the same entries");

        // 5. Nothing was saved.
        assertEquals(asTheOwnerLeftIt, document(), "byte for byte what the owner left");
        assertEquals(Instant.parse("2026-12-30T11:00:00Z"), Files.getLastModifiedTime(file).toInstant(),
                "the document was not written at all");
        assertEquals(2, library().bookmarks().size(), "no duplicate, and M 81 has not come back");
    }

    @Test
    void theSameHoldsWhenTheOwnerRenamedAndMovedTheReviewFolder() throws Exception {
        String task = operations.openTask("captures/2026-12-29", "Captures 2026-12-29", false).task();
        operations.put(task, theImport());
        DocumentBookmarkLibrary app = owner();
        String sessions = app.addFolder(BookmarkLibrary.ROOT, 0, "Sessions");
        app.rename(task, "December, good night", app.version(task));
        app.move(task, sessions, 0);
        restart();

        BookmarkOperations.Opened again = operations.openTask("captures/2026-12-29", "ignored", false);
        assertEquals(task, again.task(), "the task is its folder, wherever it is");
        assertEquals("December, good night", again.folder(), "under the owner's name, never put back");
        assertEquals(List.of(Outcome.UNCHANGED, Outcome.UNCHANGED, Outcome.UNCHANGED),
                outcomes(operations.put(task, theImport())));
        // And a correction still reaches an entry inside it.
        Item corrected = with(theImport().get(0), Instant.parse("2026-12-29T20:42:10Z"));
        assertEquals(List.of(Outcome.UPDATED), outcomes(operations.put(task, List.of(corrected))));
        assertEquals(List.of("Sessions"), operations.tasks().get(0).path());
    }

    // --------------------------------------------------- retries and rules

    @Test
    void aRetryThatFindsEverythingAsItShouldBeSavesNothing() throws Exception {
        String task = operations.openTask("t", "Task", false).task();
        operations.put(task, theImport());
        Path file = folder.resolve("bookmarks.json");
        Path record = folder.resolve("bookmarks-integration.json");
        FileTime then = FileTime.from(Instant.parse("2026-01-01T00:00:00Z"));
        Files.setLastModifiedTime(file, then);
        Files.setLastModifiedTime(record, then);

        assertEquals(List.of(Outcome.UNCHANGED, Outcome.UNCHANGED, Outcome.UNCHANGED),
                outcomes(operations.put(task, theImport())));
        assertEquals(then, Files.getLastModifiedTime(file));
        assertEquals(then, Files.getLastModifiedTime(record), "not even the integration's own record");
    }

    @Test
    void theOwnersWordOverridesYoursAndRemovedAndNothingElseDoes() throws Exception {
        String task = operations.openTask("t", "Task", false).task();
        List<Result> made = operations.put(task, theImport());
        DocumentBookmarkLibrary app = owner();
        Node.Bookmark was = (Node.Bookmark) library().find(made.get(0).id()).orElseThrow();
        app.update(was.id(), new BookmarkLibrary.Draft("M 33, mine", was.view(), was.subjects(),
                was.primary(), was.time(), was.place(), was.note()), app.version(was.id()));
        app.remove(made.get(2).id());
        restart();

        // The owner says: replace mine, and make M 81 again.
        List<Result> forced = operations.put(task, List.of(
                replacing(theImport().get(0), read("M 33, mine")), again(theImport().get(2))));
        assertEquals(List.of(Outcome.UPDATED, Outcome.CREATED), outcomes(forced));
        assertEquals("M 33", ((Node.Bookmark) library().find(made.get(0).id()).orElseThrow()).title());
        assertEquals(made.get(2).id(), forced.get(1).id(), "made again under the same identity");
        // And both are the operations' own again.
        restart();
        assertEquals(List.of(Outcome.UNCHANGED, Outcome.UNCHANGED, Outcome.UNCHANGED),
                outcomes(operations.put(task, theImport())));
    }

    /**
     * The contract the owner asked to have made certain (2026-12-31): an
     * edit of the owner's that the caller has not seen is never
     * overwritten, whatever the call says.
     */
    @Test
    void anEditTheCallerHasNotSeenIsNeverReplaced() throws Exception {
        String task = operations.openTask("t", "Task", false).task();
        String id = operations.put(task, theImport()).get(0).id();
        DocumentBookmarkLibrary app = owner();
        Node.Bookmark was = (Node.Bookmark) library().find(id).orElseThrow();
        app.update(id, new BookmarkLibrary.Draft("M 33, first edit", was.view(), was.subjects(),
                was.primary(), was.time(), was.place(), was.note()), app.version(id));
        // The caller reads the entry, with the owner's first edit in it...
        String seen = read("M 33, first edit");
        assertEquals(library().version(id).orElseThrow(), seen);
        // ...and before it acts, the owner edits again.
        app.update(id, new BookmarkLibrary.Draft("M 33, second edit", was.view(), was.subjects(),
                was.primary(), was.time(), was.place(), Optional.of("measured again")),
                app.version(id));
        String asTheOwnerLeftIt = document();

        List<Result> stale = operations.put(task, List.of(replacing(theImport().get(0), seen)));
        assertEquals(List.of(Outcome.YOURS), outcomes(stale), "not what the caller saw: not replaced");
        assertTrue(stale.get(0).notes().get(0).contains("changed since"), stale.get(0).notes().toString());
        assertEquals(asTheOwnerLeftIt, document());
        // A made-up version, or one of another entry, replaces nothing either.
        assertEquals(List.of(Outcome.YOURS), outcomes(operations.put(task,
                List.of(replacing(theImport().get(0), "yes")))));
        assertEquals(List.of(Outcome.YOURS), outcomes(operations.put(task,
                List.of(replacing(theImport().get(0), read("M 31"))))));
        assertEquals(asTheOwnerLeftIt, document());

        // Read again, and with the owner's word it is replaced: that edit, which was seen.
        assertEquals(List.of(Outcome.UPDATED), outcomes(operations.put(task,
                List.of(replacing(theImport().get(0), read("M 33, second edit"))))));
        assertEquals("M 33", ((Node.Bookmark) library().find(id).orElseThrow()).title());
        // An entry outside every review folder has no version to read, so none to replace with.
        assertTrue(operations.read(Optional.empty()).stream().filter(e -> e.key().isEmpty())
                .allMatch(e -> e.version().isEmpty()));
    }

    @Test
    void anEntryTheOwnerMovedOutIsNeverReachedAgainEvenWithTheOwnersWord() throws Exception {
        String task = operations.openTask("t", "Task", false).task();
        List<Result> made = operations.put(task, theImport());
        owner().move(made.get(0).id(), BookmarkLibrary.ROOT, 0);
        String before = document();
        assertEquals(List.of(Outcome.ACCEPTED),
                outcomes(operations.put(task, List.of(again(replacing(with(theImport().get(0),
                        Instant.parse("2026-12-29T23:00:00Z")), library().version(made.get(0).id())
                        .orElseThrow()))))),
                "outside the review folder is outside the boundary, whatever the call says");
        assertEquals(before, document());
    }

    @Test
    void aPlanIsFoldersAndUntimedTargetsAndAMovedOutNightTakesNoMore() throws Exception {
        String task = operations.openTask("plan/january", "Plan \u00b7 January galaxies", false).task();
        List<Result> made = operations.put(task, List.of(
                folderItem("night-1", "Night 1 \u00b7 8 January"),
                target("night-1/m81", "night-1", "M 81", M81),
                folderItem("night-2", "Night 2 \u00b7 9 January"),
                target("night-2/m33", "night-2", "M 33", M33)));
        assertEquals(List.of(Outcome.CREATED, Outcome.CREATED, Outcome.CREATED, Outcome.CREATED),
                outcomes(made));
        Node.Bookmark m81 = (Node.Bookmark) library().find(made.get(1).id()).orElseThrow();
        assertTrue(m81.time().isEmpty(), "a planned target is untimed");
        assertEquals(Optional.of("After 21:00."), m81.note(), "its constraint is in the note");
        Node.Folder night1 = (Node.Folder) library().find(made.get(0).id()).orElseThrow();
        assertEquals(List.of(m81.id()), night1.children().stream().map(Node::id).toList());

        // A time the owner actually gave is an event time, not an observation.
        Item occultation = with(target("night-1/occ", "night-1", "Occultation", M33),
                Instant.parse("2027-01-08T22:14:30Z"));
        String occ = operations.put(task, List.of(occultation)).get(0).id();
        assertEquals(ChartTime.Purpose.EVENT,
                ((Node.Bookmark) library().find(occ).orElseThrow()).time().orElseThrow().purpose());

        // The owner takes night 1 into the permanent library.
        owner().move(made.get(0).id(), BookmarkLibrary.ROOT, 0);
        List<Result> later = operations.put(task, List.of(
                target("night-1/m31", "night-1", "M 31", M31),
                target("night-2/m31", "night-2", "M 31", M31)));
        assertEquals(List.of(Outcome.ORPHANED, Outcome.CREATED), outcomes(later),
                "its folder is no longer the task's; the other night still is");
    }

    @Test
    void aDeletedReviewFolderEndsTheTaskUntilTheOwnerSaysToStartOver() throws Exception {
        String task = operations.openTask("t", "Task", false).task();
        operations.put(task, theImport());
        owner().removeFolder(task, BookmarkLibrary.Contents.DELETE);
        restart();

        Refused over = assertThrows(Refused.class, () -> operations.put(task, theImport()));
        assertTrue(over.getMessage().contains("task is over"), over.getMessage());
        BookmarkOperations.Opened opened = operations.openTask("t", "Task", false);
        assertTrue(opened.over(), "it is said, and no folder is made");
        assertEquals(0, library().folders().size());

        BookmarkOperations.Opened fresh = operations.openTask("t", "Task", true);
        assertTrue(fresh.made());
        assertNotEquals(task, fresh.task());
        assertEquals(List.of(Outcome.CREATED, Outcome.CREATED, Outcome.CREATED),
                outcomes(operations.put(fresh.task(), theImport())), "a new task, new entries");
    }

    @Test
    void reviewFoldersAreUniquelyNamedAndOneKeyIsOneFolder() throws Exception {
        owner().addFolder(BookmarkLibrary.ROOT, 0, "Captures \u00b7 review");
        BookmarkOperations.Opened a = operations.openTask("a", "Captures", false);
        BookmarkOperations.Opened b = operations.openTask("b", "Captures", false);
        assertEquals("Captures \u00b7 review 2", a.folder());
        assertEquals("Captures \u00b7 review 3", b.folder());
        assertEquals(a.task(), operations.openTask("a", "Captures", false).task());
        assertEquals(3, library().folders().size());
        assertEquals(2, operations.tasks().size());
    }

    /**
     * Found by the owner's hands-on test: a session started later could
     * not address what an earlier one wrote, because nothing told it the
     * keys. A read gives them, for entries still in their review folder.
     */
    @Test
    void aLaterSessionReadsTheKeysOfWhatAnEarlierOneWrote() throws Exception {
        String task = operations.openTask("plan/january", "Plan", false).task();
        operations.put(task, List.of(folderItem("night-1", "Night 1"),
                target("night-1/m81", "night-1", "M 81", M81), target("loose", null, "M 33", M33)));
        owner().add(BookmarkLibrary.ROOT, 0, new BookmarkLibrary.Draft("Mine",
                new SavedView(10, 41, 4), List.of(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty()));
        restart();

        java.util.Map<String, Optional<String>> keys = new java.util.LinkedHashMap<>();
        operations.read(Optional.empty()).forEach(e -> keys.put(e.title(), e.key()));
        assertEquals(Optional.of("night-1"), keys.get("Night 1"));
        assertEquals(Optional.of("night-1/m81"), keys.get("M 81"));
        assertEquals(Optional.of("loose"), keys.get("M 33"));
        assertEquals(Optional.empty(), keys.get("Plan \u00b7 review"), "the task folder is the task, not an item");
        assertEquals(Optional.empty(), keys.get("Mine"), "the owner's own entry has none");

        // With the key read, the later session changes the entry and makes no second one.
        Item renamed = folderItem(keys.get("Night 1").orElseThrow(), "Night 1, late");
        assertEquals(List.of(Outcome.UPDATED), outcomes(operations.put(task, List.of(renamed))));
        assertEquals(2, library().folders().size());

        // Reading one folder gives the keys inside it too; an entry moved out has none.
        String night = derivedId(task, "night-1");
        assertEquals(List.of(Optional.of("night-1/m81")),
                operations.read(Optional.of(night)).stream().map(BookmarkOperations.Entry::key).toList());
        owner().move(derivedId(task, "loose"), BookmarkLibrary.ROOT, 0);
        assertEquals(Optional.empty(), operations.read(Optional.empty()).stream()
                .filter(e -> e.title().equals("M 33")).findFirst().orElseThrow().key());
    }

    private static String derivedId(String task, String key) {
        return BookmarkOperations.derived(task, key);
    }

    // ------------------------------------------------- a call that died

    /** A store whose nth write fails, as a process dying there would leave things. */
    private IntegrationStore dyingAt(int nth) {
        IntegrationStore real = IntegrationStore.inFolder(folder);
        AtomicInteger writes = new AtomicInteger();
        return new IntegrationStore() {
            @Override
            public IntegrationState read() throws IOException {
                return real.read();
            }

            @Override
            public void write(IntegrationState state) throws IOException {
                if (writes.incrementAndGet() == nth) {
                    throw new IOException("the adapter died here");
                }
                real.write(state);
            }
        };
    }

    @Test
    void aCallThatDiedAfterSavingIsRecognisedAsItsOwn() throws Exception {
        String task = operations.openTask("t", "Task", false).task();
        // Dies on the second write of the put: the library is saved, the
        // record of it is not.
        BookmarkOperations dying = new BookmarkOperations(open(), dyingAt(2), ATLAS, CLOCK, "7.6.0-test");
        assertThrows(IOException.class, () -> dying.put(task, theImport()));
        assertEquals(3, library().bookmarks().size(), "the call did save");
        // The owner deletes one before the adapter is back.
        Node.Bookmark m81 = library().bookmarks().get(2);
        owner().remove(m81.id());
        restart();

        assertEquals(List.of(Outcome.UNCHANGED, Outcome.UNCHANGED, Outcome.REMOVED),
                outcomes(operations.put(task, theImport())),
                "two are there as the call was to leave them, so it saved: the third was deleted");
        assertEquals(2, library().bookmarks().size(), "and is not made again");
    }

    @Test
    void underDoubtNothingIsMadeAgainOrReplaced() throws Exception {
        String task = operations.openTask("t", "Task", false).task();
        // Dies before the library is saved at all... or saved, and the
        // owner then deleted everything: the two cannot be told apart.
        BookmarkOperations dying = new BookmarkOperations(open(), dyingAt(2), ATLAS, CLOCK, "7.6.0-test");
        assertThrows(IOException.class, () -> dying.put(task, theImport()));
        DocumentBookmarkLibrary app = owner();
        for (Node.Bookmark b : library().bookmarks()) {
            app.remove(b.id());
        }
        String before = document();
        restart();

        assertEquals(List.of(Outcome.INTERRUPTED, Outcome.INTERRUPTED, Outcome.INTERRUPTED),
                outcomes(operations.put(task, theImport())));
        assertEquals(before, document(), "nothing is made again without the owner's word");
        assertEquals(List.of(Outcome.CREATED),
                outcomes(operations.put(task, List.of(again(theImport().get(0))))),
                "with it, it is");
    }

    @Test
    void aTaskWhoseFolderWasSavedButNotRecordedIsAdoptedNotMadeTwice() throws Exception {
        // Dies on the first write of the open: the review folder is in
        // the library, the record of the task is not.
        BookmarkOperations dying = new BookmarkOperations(open(), dyingAt(1), ATLAS, CLOCK, "7.6.0-test");
        assertThrows(IOException.class, () -> dying.openTask("t", "Task", false));
        assertEquals(1, library().folders().size(), "the folder was saved");
        assertTrue(IntegrationStore.inFolder(folder).read().tasks().isEmpty(), "and nothing records it");
        restart();

        BookmarkOperations.Opened opened = operations.openTask("t", "Task", false);
        assertEquals("Task \u00b7 review", opened.folder());
        assertEquals(1, library().folders().size(), "the same folder, not a second one");
        assertEquals(List.of(Outcome.CREATED, Outcome.CREATED, Outcome.CREATED),
                outcomes(operations.put(opened.task(), theImport())));
        assertEquals(opened.task(), operations.openTask("t", "Task", false).task());
    }

    // ------------------------------------------------------ the boundary

    @Test
    void theIntegrationIsOffUntilTheOwnerTurnsItOnAndIsHonouredWithTheApplicationClosed()
            throws Exception {
        Files.delete(folder.resolve("bookmarks-integration.json"));
        restart();
        assertFalse(operations.status().enabled(), "no record of the owner's choice is off");
        for (ThrowingCall call : List.<ThrowingCall>of(
                () -> operations.read(Optional.empty()),
                () -> operations.lookup("M 33"),
                () -> operations.tasks(),
                () -> operations.openTask("t", "Task", false),
                () -> operations.put("x", List.of()))) {
            Refused off = assertThrows(Refused.class, call::call);
            assertTrue(off.getMessage().contains("Integration"), off.getMessage());
        }
        assertFalse(Files.exists(folder.resolve("bookmarks.json")), "and nothing was made");

        // Turned off again while the adapter runs: the next call sees it.
        IntegrationStore.inFolder(folder).write(IntegrationState.initial().withEnabled(true));
        String task = operations.openTask("t", "Task", false).task();
        IntegrationStore.inFolder(folder).write(
                IntegrationStore.inFolder(folder).read().withEnabled(false));
        assertThrows(Refused.class, () -> operations.put(task, theImport()));
    }

    @FunctionalInterface
    private interface ThrowingCall {
        void call() throws Exception;
    }

    @Test
    void anIntegrationFileThatCannotBeUnderstoodIsNeverReadAsOn() throws Exception {
        Files.writeString(folder.resolve("bookmarks-integration.json"), "{ \"enabled\": true }");
        restart();
        assertThrows(IOException.class, () -> operations.openTask("t", "Task", false));
        assertFalse(Files.exists(folder.resolve("bookmarks.json")));
    }

    @Test
    void readingIsTaskScopedUnlessTheOwnerAllowsTheWholeLibrary() throws Exception {
        DocumentBookmarkLibrary app = owner();
        String own = app.add(BookmarkLibrary.ROOT, 0, new BookmarkLibrary.Draft("My back garden",
                new SavedView(10, 41, 4), List.of(M31), Optional.of(M31),
                Optional.of(new ChartTime(NIGHT, ChartTime.Purpose.OBSERVATION)), Optional.of(SITE),
                Optional.of("with K., cold")));
        String task = operations.openTask("t", "Task", false).task();
        String m33 = operations.put(task, theImport().subList(0, 1)).get(0).id();

        List<BookmarkOperations.Entry> read = operations.read(Optional.empty());
        BookmarkOperations.Entry theirs = read.stream().filter(e -> e.id().equals(own)).findFirst()
                .orElseThrow();
        assertEquals("My back garden", theirs.title(), "enough to find a place by");
        assertEquals("observation", theirs.kind());
        assertTrue(theirs.detail().isEmpty(), "no note, no place, no time, no view, no subject");
        BookmarkOperations.Entry written = read.stream().filter(e -> e.id().equals(m33)).findFirst()
                .orElseThrow();
        assertEquals(Optional.of(SITE), written.detail().orElseThrow().place(),
                "inside the review folder, everything");

        // The owner's explicit choice.
        IntegrationStore store = IntegrationStore.inFolder(folder);
        store.write(store.read().withReading(IntegrationState.Reading.LIBRARY));
        assertEquals(Optional.of("with K., cold"), operations.read(Optional.empty()).stream()
                .filter(e -> e.id().equals(own)).findFirst().orElseThrow().detail().orElseThrow().note());
    }

    @Test
    void aWriteThatWouldRaiseTheFormatIsRefusedWhole() throws Exception {
        String task = operations.openTask("t", "Task", false).task();
        Item m32 = new Item("M31/M32", Kind.OBJECT, Optional.of("2026-12-29/M31"), "M 32",
                Optional.empty(), Optional.of(new View(10.6743, 40.8653, 0.5)), false, Optional.empty(),
                Optional.empty(), Optional.empty(), Map.of(), Optional.empty(), false);
        assertEquals(1, library().format());

        Refused refused = assertThrows(Refused.class,
                () -> operations.put(task, List.of(theImport().get(1), m32)));
        assertTrue(refused.getMessage().contains("format version 3"), refused.getMessage());
        assertEquals(0, library().bookmarks().size(), "not even the observation beside it was saved");

        // Once the owner has added a first object in the application, it is allowed.
        operations.put(task, List.of(theImport().get(1)));
        DocumentBookmarkLibrary app = owner();
        app.addObject(library().bookmarks().get(0).id(), 0, new BookmarkLibrary.ObjectDraft("M 110",
                new SavedView(10.092, 41.6853, 1), Optional.empty(), Optional.empty(), List.of()));
        assertEquals(3, library().format());
        assertEquals(List.of(Outcome.CREATED), outcomes(operations.put(task, List.of(m32))));
        assertEquals(2, library().objects());

        // A field value only for a field the folder already has.
        Item valued = new Item("v", Kind.BOOKMARK, Optional.empty(), "Valued", Optional.empty(),
                Optional.of(new View(1, 1, 1)), false, Optional.empty(), Optional.empty(),
                Optional.empty(), Map.of("Image", "file:///x.fits"), Optional.empty(), false);
        assertTrue(assertThrows(Refused.class, () -> operations.put(task, List.of(valued)))
                .getMessage().contains("no field named Image"));
    }

    @Test
    void lookupIsExactOrSaysItIsNotAndJupiterIsNeverTheNebula() throws Exception {
        assertEquals(Answer.EXACT, operations.lookup("M 33").answer());
        assertEquals(M33, operations.lookup("m33").candidates().get(0).subject(), "spacing and case apart");
        assertEquals(Answer.EXACT, operations.lookup("NGC 598").answer());

        BookmarkOperations.Lookup jupiter = operations.lookup("Jupiter");
        assertEquals(Answer.NONE, jupiter.answer());
        assertTrue(jupiter.candidates().isEmpty(), "not the Ghost of Jupiter, not anything");
        assertTrue(jupiter.reason().contains("Solar System"), jupiter.reason());

        BookmarkOperations.Lookup ghost = operations.lookup("Jupiter's Ghost");
        assertEquals(Answer.UNCERTAIN, ghost.answer(), "found by a name, which is not a designation");
        assertEquals(List.of(GHOST), ghost.candidates().stream().map(Candidate::subject).toList());
        assertEquals(Answer.UNCERTAIN, operations.lookup("M 3").answer(),
                "the start of two designations is neither");
        assertEquals(Answer.NONE, operations.lookup("nonsense xyz").answer());
    }

    @Test
    void whatTheServiceLeavesToItsCallersIsCheckedHere() throws Exception {
        String task = operations.openTask("t", "Task", false).task();
        // A name is not an identity; a body is not supported; an unknown identity is refused.
        for (Subject wrong : List.of(new Subject(Subject.Kind.DEEP_SKY, "Triangulum Galaxy"),
                new Subject(Subject.Kind.BODY, "jupiter"), new Subject(Subject.Kind.STAR, "NGC 598"))) {
            Item item = new Item("k", Kind.BOOKMARK, Optional.empty(), "x", Optional.of(wrong),
                    Optional.of(new View(1, 1, 1)), false, Optional.empty(), Optional.empty(),
                    Optional.empty(), Map.of(), Optional.empty(), false);
            assertThrows(Refused.class, () -> operations.put(task, List.of(item)), wrong.toString());
        }
        // A field the atlas does not draw is moved to the next one up, and said.
        Item wide = new Item("w", Kind.BOOKMARK, Optional.empty(), "  Wide  ", Optional.empty(),
                Optional.of(new View(23.4620, 30.6602, 1.7)), false, Optional.empty(), Optional.empty(),
                Optional.of("  "), Map.of(), Optional.empty(), false);
        Result stored = operations.put(task, List.of(wide)).get(0);
        assertEquals(List.of("field 1.7\u00b0 stored as 2\u00b0"), stored.notes());
        Node.Bookmark kept = (Node.Bookmark) library().find(stored.id()).orElseThrow();
        assertEquals("Wide", kept.title(), "titles are trimmed");
        assertTrue(kept.note().isEmpty(), "a blank note is no note");
        // An observation needs both a time and a place; the whole sky too.
        Item noPlace = new Item("n", Kind.OBSERVATION, Optional.empty(), "x", Optional.empty(),
                Optional.of(new View(1, 1, 1)), false, Optional.of(NIGHT), Optional.empty(),
                Optional.empty(), Map.of(), Optional.empty(), false);
        assertThrows(Refused.class, () -> operations.put(task, List.of(noPlace)));
        Item sky = new Item("s", Kind.BOOKMARK, Optional.empty(), "x", Optional.empty(), Optional.empty(),
                true, Optional.empty(), Optional.empty(), Optional.empty(), Map.of(), Optional.empty(), false);
        assertThrows(Refused.class, () -> operations.put(task, List.of(sky)));
        // The same key twice, a blank title, too many.
        assertThrows(Refused.class, () -> operations.put(task, List.of(wide, wide)));
        assertThrows(Refused.class, () -> operations.put(task, List.of(folderItem("f", "  "))));
        assertThrows(Refused.class, () -> operations.put(task,
                java.util.Collections.nCopies(BookmarkOperations.MOST_ITEMS + 1, wide)));
        // Folders go only so deep.
        java.util.List<Item> nest = new java.util.ArrayList<>();
        for (int i = 1; i <= BookmarkOperations.DEEPEST + 1; i++) {
            nest.add(new Item("d" + i, Kind.FOLDER, i == 1 ? Optional.empty() : Optional.of("d" + (i - 1)),
                    "Level " + i, Optional.empty(), Optional.empty(), false, Optional.empty(),
                    Optional.empty(), Optional.empty(), Map.of(), Optional.empty(), false));
        }
        String before = document();
        assertThrows(Refused.class, () -> operations.put(task, nest));
        assertEquals(before, document(), "all of a call, or none");
    }

    @Test
    void aRestoreNeverCausesADuplicateOrAnOverwrite() throws Exception {
        String task = operations.openTask("t", "Task", false).task();
        operations.put(task, theImport().subList(0, 1));
        Path early = folder.resolve("early.json");
        owner().exportTo(early);
        operations.put(task, theImport());
        Path full = folder.resolve("full.json");
        owner().exportTo(full);
        // The operations then correct M 33, so the export is an earlier time's.
        operations.put(task, List.of(with(theImport().get(0), Instant.parse("2026-12-29T20:42:10Z"))));

        // Restored to the full export: M 33 is as it was at an earlier time.
        owner().restoreFrom(full);
        restart();
        assertEquals(List.of(Outcome.YOURS, Outcome.UNCHANGED, Outcome.UNCHANGED),
                outcomes(operations.put(task, List.of(
                        with(theImport().get(0), Instant.parse("2026-12-29T20:42:10Z")),
                        theImport().get(1), theImport().get(2)))),
                "what differs from what was last written is not overwritten");

        // Restored to the early export: two entries are not there.
        owner().restoreFrom(early);
        restart();
        assertEquals(List.of(Outcome.REMOVED, Outcome.REMOVED),
                outcomes(operations.put(task, theImport().subList(1, 3))),
                "and are not made again without the owner's word");
        assertEquals(1, library().bookmarks().size());
    }

    @Test
    void aLibraryThatIsNewerOrUnreadableIsReadAsThatAndNeverWritten() throws Exception {
        String task = operations.openTask("t", "Task", false).task();
        String newer = document().replaceFirst("\"version\": \\d+", "\"version\": 99");
        Files.writeString(folder.resolve("bookmarks.json"), newer);
        assertEquals("newer", operations.status().library());
        assertThrows(Refused.class, () -> operations.put(task, theImport()));
        assertEquals(newer, document());
    }
}
