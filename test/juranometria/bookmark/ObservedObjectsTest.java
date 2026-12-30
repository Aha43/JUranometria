package juranometria.bookmark;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Objects bookmarked inside an observation, in the library and its document
 * (#766, ruled on #765): only a bookmark with an observation time and a
 * place holds them, and keeps both while it does; an object has its own
 * title, view, target, note and values, and reads its time, its place and
 * every value it lacks from its observation; objects follow their
 * observation; the first one makes the library format 3, for good; a
 * library without one is written as it always was; export and restore are
 * exact.
 */
class ObservedObjectsTest {

    private static final Subject M13 = new Subject(Subject.Kind.DEEP_SKY, "NGC 6205");
    private static final Subject NGC6207 = new Subject(Subject.Kind.DEEP_SKY, "NGC 6207");
    private static final Instant SEEN = Instant.parse("2027-05-14T22:30:00Z");
    private static final Place HOME = new Place(59.913, 10.752);

    @TempDir
    Path folder;

    private final AtomicInteger ids = new AtomicInteger();

    private DocumentBookmarkLibrary open() {
        return DocumentBookmarkLibrary.open(folder, "7.4.0-test", () -> "id-" + ids.incrementAndGet(),
                Clock.fixed(Instant.parse("2027-05-15T08:00:00Z"), ZoneOffset.UTC),
                (from, to) -> Files.move(from, to, StandardCopyOption.REPLACE_EXISTING));
    }

    private String document() throws Exception {
        return Files.readString(folder.resolve("bookmarks.json"), StandardCharsets.UTF_8);
    }

    private static Library now(BookmarkLibrary lib) {
        return ((LibraryState.Available) lib.state()).library();
    }

    private static BookmarkLibrary.Draft observation(Optional<ChartTime> time, Optional<Place> place,
                                                     List<FieldValue> values) {
        return new BookmarkLibrary.Draft("M 13, wide field", new SavedView(250.42, 36.46, 2), List.of(M13),
                Optional.of(M13), time, place, Optional.of("Clear, no Moon"), values);
    }

    private static BookmarkLibrary.Draft observation(List<FieldValue> values) {
        return observation(Optional.of(new ChartTime(SEEN, ChartTime.Purpose.OBSERVATION)), Optional.of(HOME),
                values);
    }

    private static BookmarkLibrary.ObjectDraft object(String title, Optional<Subject> target,
                                                      List<FieldValue> values) {
        return new BookmarkLibrary.ObjectDraft(title, new SavedView(250.0, 36.8, 1), target,
                Optional.of("Edge-on, faint"), values);
    }

    private static Node.Bookmark bookmark(BookmarkLibrary lib, String id) {
        return (Node.Bookmark) now(lib).find(id).orElseThrow();
    }

    @Test
    void theFirstObjectMakesTheLibraryFormatThreeForGoodAndALibraryWithoutOneIsWrittenAsBefore()
            throws Exception {
        DocumentBookmarkLibrary lib = open();
        String m13 = lib.add(BookmarkLibrary.ROOT, 0, observation(List.of()));
        String before = document();
        assertTrue(before.contains("\"version\": 1"), "a library without objects stays what it was");
        assertFalse(before.contains("objects"));

        String galaxy = lib.addObject(m13, 0, object("NGC 6207", Optional.of(NGC6207), List.of()));
        assertEquals(Library.WITH_OBJECTS, now(lib).format());
        assertTrue(document().contains("\"version\": 3"));
        assertTrue(document().contains("\"objects\""));

        lib.removeObject(galaxy);
        assertTrue(document().contains("\"version\": 3"), "format 3 stays after the last object is removed");
        assertFalse(document().contains("\"objects\""), "an observation without objects writes no member");
        assertEquals(before.replace("\"version\": 1", "\"version\": 3"), document(),
                "and apart from the version the document is as it was");
        assertEquals(Library.WITH_OBJECTS, now(open()).format(), "also after it is read again");
    }

    @Test
    void onlyABookmarkWithAnObservationTimeAndAPlaceHoldsObjects() throws Exception {
        DocumentBookmarkLibrary lib = open();
        ChartTime seen = new ChartTime(SEEN, ChartTime.Purpose.OBSERVATION);
        String untimed = lib.add(BookmarkLibrary.ROOT, 0, observation(Optional.empty(), Optional.of(HOME), List.of()));
        String event = lib.add(BookmarkLibrary.ROOT, 1, observation(
                Optional.of(new ChartTime(SEEN, ChartTime.Purpose.EVENT)), Optional.of(HOME), List.of()));
        String nowhere = lib.add(BookmarkLibrary.ROOT, 2, observation(Optional.of(seen), Optional.empty(), List.of()));
        String before = document();
        for (String id : List.of(untimed, event, nowhere)) {
            assertThrows(IllegalArgumentException.class,
                    () -> lib.addObject(id, 0, object("NGC 6207", Optional.of(NGC6207), List.of())));
        }
        assertEquals(before, document(), "a refused object changes nothing");

        String m13 = lib.add(BookmarkLibrary.ROOT, 3, observation(List.of()));
        lib.addObject(m13, 0, object("NGC 6207", Optional.of(NGC6207), List.of()));
        String held = document();
        for (BookmarkLibrary.Draft lost : List.of(
                observation(Optional.empty(), Optional.of(HOME), List.of()),
                observation(Optional.of(new ChartTime(SEEN, ChartTime.Purpose.EVENT)), Optional.of(HOME), List.of()),
                observation(Optional.of(seen), Optional.empty(), List.of()))) {
            assertThrows(IllegalArgumentException.class, () -> lib.update(m13, lost, lib.version(m13)),
                    "an observation that holds objects keeps its observation time and its place");
        }
        assertEquals(held, document());
    }

    @Test
    void anObjectReadsItsTimePlaceAndMissingValuesFromItsObservationAlsoAfterTheObservationIsEdited()
            throws Exception {
        DocumentBookmarkLibrary lib = open();
        String imaging = lib.addFolder(BookmarkLibrary.ROOT, 0, "Imaging");
        lib.updateFolder(imaging, "Imaging", BookmarkLibrary.ROOT, List.of(
                new BookmarkLibrary.FieldDraft(Optional.empty(), "Image link", FieldDefinition.LINK),
                new BookmarkLibrary.FieldDraft(Optional.empty(), "Notes on object", FieldDefinition.TEXT)), lib.version(imaging));
        List<FieldDefinition> fields = ((Node.Folder) now(lib).find(imaging).orElseThrow()).fields();
        String link = fields.get(0).id();
        String notes = fields.get(1).id();
        String m13 = lib.add(imaging, 0, observation(List.of(
                new FieldValue(link, "https://example.org/m13.jpg"), new FieldValue(notes, "the cluster"))));
        String galaxy = lib.addObject(m13, 0, object("NGC 6207", Optional.of(NGC6207),
                List.of(new FieldValue(notes, "the little galaxy"))));
        String field = lib.addObject(m13, 1, object("A faint smudge", Optional.empty(), List.of()));

        Library.Held held = now(lib).object(galaxy).orElseThrow();
        assertEquals(List.of(new FieldValue(notes, "the little galaxy")), held.object().values(),
                "only its own text is stored");
        assertFalse(document().split("\"objects\"")[1].contains("m13.jpg"), "the observation's is never copied");
        Node.Bookmark opens = held.object().opening(held.observation());
        assertEquals(Optional.of(new ChartTime(SEEN, ChartTime.Purpose.OBSERVATION)), opens.time());
        assertEquals(Optional.of(HOME), opens.place());
        assertEquals(new SavedView(250.0, 36.8, 1), opens.view(), "its own view");
        assertEquals(List.of(NGC6207), opens.subjects(), "nothing of the observation's selection");
        assertEquals(Optional.of(NGC6207), opens.primary());
        assertEquals(List.of(new FieldValue(notes, "the little galaxy"),
                new FieldValue(link, "https://example.org/m13.jpg")), opens.values(),
                "its own text, and the observation's where it has none");
        assertTrue(held.object().takes(link));
        assertFalse(held.object().takes(notes));

        Library.Held viewOnly = now(lib).object(field).orElseThrow();
        Node.Bookmark alone = viewOnly.object().opening(viewOnly.observation());
        assertTrue(alone.subjects().isEmpty(), "an object without a target is its view alone");
        assertTrue(alone.primary().isEmpty());

        // The observation's time, place and image link are edited: its objects follow.
        Instant corrected = Instant.parse("2027-05-14T23:05:00Z");
        Place away = new Place(60.5, 9.1);
        lib.update(m13, observation(Optional.of(new ChartTime(corrected, ChartTime.Purpose.OBSERVATION)),
                Optional.of(away), List.of(new FieldValue(link, "https://example.org/m13-v2.jpg"))), lib.version(m13));
        assertEquals(2, bookmark(lib, m13).objects().size(), "an edit of the observation keeps its objects");
        Library.Held after = now(lib).object(galaxy).orElseThrow();
        Node.Bookmark reopened = after.object().opening(after.observation());
        assertEquals(corrected, reopened.time().orElseThrow().instant());
        assertEquals(Optional.of(away), reopened.place());
        assertEquals(List.of(new FieldValue(notes, "the little galaxy"),
                new FieldValue(link, "https://example.org/m13-v2.jpg")), reopened.values());
    }

    @Test
    void objectsAreOrderedEditedAndRemovedInsideTheirObservationAndGoWithIt() throws Exception {
        DocumentBookmarkLibrary lib = open();
        String imaging = lib.addFolder(BookmarkLibrary.ROOT, 0, "Imaging");
        lib.updateFolder(imaging, "Imaging", BookmarkLibrary.ROOT, List.of(
                new BookmarkLibrary.FieldDraft(Optional.empty(), "Notes on object", FieldDefinition.TEXT)), lib.version(imaging));
        String notes = ((Node.Folder) now(lib).find(imaging).orElseThrow()).fields().get(0).id();
        String other = lib.addFolder(BookmarkLibrary.ROOT, 1, "Elsewhere");
        String m13 = lib.add(imaging, 0, observation(List.of()));
        String a = lib.addObject(m13, Integer.MAX_VALUE, object("A", Optional.of(NGC6207),
                List.of(new FieldValue(notes, "kept"))));
        String b = lib.addObject(m13, Integer.MAX_VALUE, object("B", Optional.empty(), List.of()));
        String c = lib.addObject(m13, Integer.MAX_VALUE, object("C", Optional.empty(), List.of()));
        assertEquals(3, now(lib).objects());

        lib.moveObject(c, 0);
        assertEquals(List.of("C", "A", "B"), bookmark(lib, m13).objects().stream().map(ObservedObject::title).toList());
        lib.updateObject(b, object("B, renamed", Optional.of(M13), List.of()), lib.version(b));
        assertEquals(List.of(c, a, b), bookmark(lib, m13).objects().stream().map(ObservedObject::id).toList(),
                "an edit keeps the object's identity and place");
        assertEquals("B, renamed", now(lib).object(b).orElseThrow().object().title());
        lib.removeObject(c);
        assertEquals(List.of(a, b), bookmark(lib, m13).objects().stream().map(ObservedObject::id).toList());
        assertThrows(IllegalArgumentException.class, () -> lib.removeObject(c));

        // Moved out of the folder that defines the field: the objects go too, and the text keeps its name.
        lib.move(m13, other, 0);
        assertEquals(other, TreeBookmarkLibrary.parentOf(now(lib), m13));
        FieldValue moved = now(lib).object(a).orElseThrow().object().values().get(0);
        assertEquals(Optional.of(new FieldValue.Last("Notes on object", FieldDefinition.TEXT)), moved.last());
        assertEquals("kept", moved.value());
        lib.move(m13, imaging, 0);
        assertEquals(List.of(new FieldValue(notes, "kept")), now(lib).object(a).orElseThrow().object().values(),
                "back in reach, the field's own name is the folder's again");

        // Deleted: the observation and its objects together.
        lib.remove(m13);
        assertEquals(0, now(lib).objects());
        assertTrue(now(lib).object(a).isEmpty());
        assertFalse(document().contains("\"objects\""));
    }

    @Test
    void theDocumentIsReadBackExactlyAndExportThenRestoreGivesTheSameDocument() throws Exception {
        DocumentBookmarkLibrary lib = open();
        String m13 = lib.add(BookmarkLibrary.ROOT, 0, observation(List.of()));
        lib.addObject(m13, 0, object("NGC 6207", Optional.of(NGC6207), List.of()));
        lib.addObject(m13, 1, new BookmarkLibrary.ObjectDraft("A faint smudge", new SavedView(250.9, 36.1, 1),
                Optional.empty(), Optional.empty(), List.of()));
        String written = document();
        BookmarkDocument.Usable read = assertInstanceOf(BookmarkDocument.Usable.class, BookmarkDocument.read(written));
        assertEquals(now(lib), read.library());
        assertEquals(written, BookmarkDocument.text(read.library()));
        assertTrue(read.library().kept().isEmpty());

        Path export = folder.resolve("export.json");
        lib.exportTo(export);
        assertEquals(written, Files.readString(export, StandardCharsets.UTF_8));
        lib.remove(m13);
        assertInstanceOf(BookmarkLibrary.RestoreSummary.Restorable.class, lib.inspect(export));
        lib.restoreFrom(export);
        assertEquals(written, document(), "export then restore gives the identical document");
        assertEquals(2, now(lib).objects());
    }

    @Test
    void aRestoreFromAnExportMadeBeforeTheFirstObjectGoesBackToTheEarlierFormat() throws Exception {
        DocumentBookmarkLibrary lib = open();
        String m13 = lib.add(BookmarkLibrary.ROOT, 0, observation(List.of()));
        Path export = folder.resolve("before-objects.json");
        lib.exportTo(export);
        String before = document();
        lib.addObject(m13, 0, object("NGC 6207", Optional.of(NGC6207), List.of()));
        assertTrue(document().contains("\"version\": 3"));
        lib.restoreFrom(export);
        assertEquals(before, document(), "the way back: the library as it was, in the format it was");
        assertTrue(document().contains("\"version\": 1"));
    }

    @Test
    void anObjectsMemberIsUnknownBeforeFormatThreeAndADamagedOneKeepsItsBookmarkExactly() throws Exception {
        DocumentBookmarkLibrary lib = open();
        String m13 = lib.add(BookmarkLibrary.ROOT, 0, observation(List.of()));
        lib.addObject(m13, 0, object("NGC 6207", Optional.of(NGC6207), List.of()));
        String good = document();

        // In a version-2 document the member is unknown, as it always was: kept, never guessed at.
        Library two = assertInstanceOf(BookmarkDocument.Usable.class,
                BookmarkDocument.read(good.replace("\"version\": 3", "\"version\": 2"))).library();
        assertEquals(1, two.kept().size());
        assertTrue(two.kept().get(0).reasons().contains("an unknown field \"objects\""));
        assertEquals(good.replace("\"version\": 3", "\"version\": 2"), BookmarkDocument.text(two),
                "and written back exactly");

        // Objects without the observation's place could not be shown: the whole record is kept.
        int place = good.indexOf("\"place\"");
        String noPlace = good.substring(0, place) + good.substring(good.indexOf("\"note\"", place));
        Library damaged = assertInstanceOf(BookmarkDocument.Usable.class, BookmarkDocument.read(noPlace)).library();
        assertEquals(1, damaged.kept().size());
        assertTrue(damaged.kept().get(0).reasons()
                .contains("objects in a bookmark without an observation time and a place"));
        assertEquals(noPlace, BookmarkDocument.text(damaged));

        Library twice = assertInstanceOf(BookmarkDocument.Usable.class,
                BookmarkDocument.read(good.replace("\"id\": \"id-2\"", "\"id\": \"id-1\""))).library();
        assertEquals(1, twice.kept().size(), "an object's id is one of the library's ids");
    }
}
