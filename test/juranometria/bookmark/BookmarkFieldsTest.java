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
 * Folder-defined fields in the library and its document (#752, ruled on
 * #753): entered text survives renaming, moving and removal; a library
 * without fields is written as format 1, byte for byte; the first field
 * makes it format 2, for good; export and restore are exact.
 */
class BookmarkFieldsTest {

    private static final Path PLAIN = Path.of("docs/studies/bookmarks/examples/library.json");
    private static final Path EXAMPLES = Path.of("docs/decisions/bookmark-fields");

    @TempDir
    Path folder;

    private final AtomicInteger ids = new AtomicInteger();

    private DocumentBookmarkLibrary open() {
        return DocumentBookmarkLibrary.open(folder, "7.2.0-test", () -> "id-" + ids.incrementAndGet(),
                Clock.fixed(Instant.parse("2026-12-16T20:00:00Z"), ZoneOffset.UTC),
                (from, to) -> Files.move(from, to, StandardCopyOption.REPLACE_EXISTING));
    }

    private String document() throws Exception {
        return Files.readString(folder.resolve("bookmarks.json"), StandardCharsets.UTF_8);
    }

    private static BookmarkLibrary.FieldDraft made(String name, String type) {
        return new BookmarkLibrary.FieldDraft(Optional.empty(), name, type);
    }

    private static BookmarkLibrary.FieldDraft kept(FieldDefinition d, String name) {
        return new BookmarkLibrary.FieldDraft(Optional.of(d.id()), name, d.type());
    }

    private static Library now(BookmarkLibrary lib) {
        return ((LibraryState.Available) lib.state()).library();
    }

    private static BookmarkLibrary.Draft draft(List<FieldValue> values) {
        return new BookmarkLibrary.Draft("Crescent Nebula", new SavedView(303, 38.35, 2), List.of(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), values);
    }

    /** Imaging (three fields) ▸ December ▸ one bookmark with all three filled in. */
    private record Session(DocumentBookmarkLibrary lib, String imaging, String december, String bookmark,
                           List<FieldDefinition> fields) {
        List<FieldValue> values() {
            return ((Node.Bookmark) now(lib).find(bookmark).orElseThrow()).values();
        }

        List<String> texts() {
            return values().stream().map(FieldValue::value).toList();
        }

        List<String> labels() {
            return values().stream().map(v -> v.last().map(l -> l.name() + ":" + l.type()).orElse("-")).toList();
        }
    }

    private static final List<String> ENTERED = List.of("https://example.org/ngc-6888.jpg", "180 × 120 s", "Hα + OIII");
    private static final List<String> LABELS = List.of("Image link:link", "Exposure:text", "Filter:text");
    private static final List<String> NONE = List.of("-", "-", "-");

    private Session session() throws Exception {
        DocumentBookmarkLibrary lib = open();
        String imaging = lib.addFolder(BookmarkLibrary.ROOT, 0, "Imaging");
        lib.updateFolder(imaging, "Imaging", BookmarkLibrary.ROOT, List.of(made("Image link", "link"),
                made("Exposure", "text"), made("Filter", "text")), lib.version(imaging));
        String december = lib.addFolder(imaging, 0, "December 2026");
        List<FieldDefinition> f = ((Node.Folder) now(lib).find(imaging).orElseThrow()).fields();
        String b = lib.add(december, 0, draft(List.of(new FieldValue(f.get(0).id(), ENTERED.get(0)),
                new FieldValue(f.get(1).id(), ENTERED.get(1)), new FieldValue(f.get(2).id(), ENTERED.get(2)))));
        return new Session(lib, imaging, december, b, f);
    }

    @Test
    void renamingAFieldChangesNoBookmark() throws Exception {
        Session s = session();
        Node before = now(s.lib()).find(s.bookmark()).orElseThrow();
        s.lib().updateFolder(s.imaging(), "Imaging", BookmarkLibrary.ROOT, List.of(kept(s.fields().get(0), "Image link"),
                kept(s.fields().get(1), "Integration"), kept(s.fields().get(2), "Filter")), s.lib().version(s.imaging()));
        assertEquals("Integration", now(s.lib()).fields().get(s.fields().get(1).id()).name());
        assertEquals(before, now(s.lib()).find(s.bookmark()).orElseThrow());
    }

    @Test
    void movingOutKeepsTheTextWithItsLabelAndMovingBackRestoresTheDocument() throws Exception {
        Session s = session();
        String start = document();
        s.lib().move(s.bookmark(), BookmarkLibrary.ROOT, 9);
        assertEquals(ENTERED, s.texts());
        assertEquals(LABELS, s.labels());
        s.lib().move(s.bookmark(), s.december(), 0);
        assertEquals(start, document(), "back where it was, byte for byte");

        s.lib().move(s.december(), BookmarkLibrary.ROOT, 9);
        assertEquals(LABELS, s.labels(), "a moved folder takes its bookmarks out of reach too");
        s.lib().move(s.december(), s.imaging(), 0);
        assertEquals(start, document());

        s.lib().updateAndMove(s.bookmark(), draft(s.values()), BookmarkLibrary.ROOT, s.lib().version(s.bookmark()));
        assertEquals(ENTERED, s.texts());
        assertEquals(LABELS, s.labels(), "the editor's own change of folder");
    }

    @Test
    void removingAFieldKeepsItsTextAndBringingItBackRestoresTheDocument() throws Exception {
        Session s = session();
        String start = document();
        s.lib().updateFolder(s.imaging(), "Imaging", BookmarkLibrary.ROOT,
                List.of(kept(s.fields().get(0), "Image link"), kept(s.fields().get(1), "Exposure")), s.lib().version(s.imaging()));
        assertEquals(ENTERED, s.texts());
        assertEquals(List.of("-", "-", "Filter:text"), s.labels());
        // A new field of the same name is another field.
        s.lib().updateFolder(s.imaging(), "Imaging", BookmarkLibrary.ROOT, List.of(kept(s.fields().get(0), "Image link"),
                kept(s.fields().get(1), "Exposure"), made("Filter", "text")), s.lib().version(s.imaging()));
        assertEquals(List.of("-", "-", "Filter:text"), s.labels(), "never matched by name");
        s.lib().updateFolder(s.imaging(), "Imaging", BookmarkLibrary.ROOT, List.of(kept(s.fields().get(0), "Image link"),
                kept(s.fields().get(1), "Exposure"), kept(s.fields().get(2), "Filter")), s.lib().version(s.imaging()));
        assertEquals(start, document());
    }

    @Test
    void deletingTheFolderKeepsTheTextOfTheContentsItKeeps() throws Exception {
        Session s = session();
        s.lib().rename(s.imaging(), "Astrophotography", s.lib().version(s.imaging()));
        assertEquals(3, now(s.lib()).fields().size(), "renaming the folder keeps its fields");
        s.lib().removeFolder(s.imaging(), BookmarkLibrary.Contents.KEEP);
        assertEquals(ENTERED, s.texts());
        assertEquals(LABELS, s.labels());
    }

    @Test
    void aFolderHasANameOnceAndAFieldBelongsToOneFolder() throws Exception {
        Session s = session();
        String start = document();
        assertThrows(IllegalArgumentException.class, () -> s.lib().updateFolder(s.december(), "December 2026",
                s.imaging(), List.of(made("Filter", "text"), made("filter ", "text")), s.lib().version(s.december())));
        assertThrows(IllegalArgumentException.class, () -> s.lib().updateFolder(s.december(), "December 2026",
                s.imaging(), List.of(kept(s.fields().get(2), "Filter")), s.lib().version(s.december())));
        assertEquals(start, document(), "a refused change changes nothing");
        // The same name in the folder above is a different field, with its own value.
        s.lib().updateFolder(s.december(), "December 2026", s.imaging(), List.of(made("Filter", "text")), s.lib().version(s.december()));
        String inner = ((Node.Folder) now(s.lib()).find(s.december()).orElseThrow()).fields().get(0).id();
        List<FieldValue> both = new java.util.ArrayList<>(s.values());
        both.add(new FieldValue(inner, "SII"));
        s.lib().update(s.bookmark(), draft(both), s.lib().version(s.bookmark()));
        assertEquals(List.of(ENTERED.get(0), ENTERED.get(1), ENTERED.get(2), "SII"), s.texts());
        assertEquals(s.texts(), texts(open(), s.bookmark()), "both read back");
    }

    private static List<String> texts(BookmarkLibrary lib, String bookmark) {
        return ((Node.Bookmark) now(lib).find(bookmark).orElseThrow()).values().stream()
                .map(FieldValue::value).toList();
    }

    @Test
    void aLibraryWithoutFieldsStaysFormatOneByteForByte() throws Exception {
        String plain = Files.readString(PLAIN, StandardCharsets.UTF_8);
        Files.writeString(folder.resolve("bookmarks.json"), plain);
        DocumentBookmarkLibrary lib = open();
        assertEquals(plain, document(), "opening writes nothing");
        String temp = lib.addFolder(BookmarkLibrary.ROOT, 99, "Temporary");
        lib.updateFolder(temp, "Renamed", BookmarkLibrary.ROOT, List.of(), lib.version(temp));
        lib.removeFolder(temp, BookmarkLibrary.Contents.KEEP);
        assertEquals(plain.replaceFirst("\"writtenBy\": \"[^\"]*\"", "\"writtenBy\": \"7.2.0-test\""), document(),
                "edits without fields leave every record and the format as they were");
        Path out = folder.resolve("export.json");
        lib.exportTo(out);
        assertEquals(document(), Files.readString(out));
        assertTrue(document().contains("\"version\": 1,"));
    }

    @Test
    void theFirstFieldMakesItFormatTwoWithEveryOldRecordUnchangedAndItStaysSo() throws Exception {
        String plain = Files.readString(PLAIN, StandardCharsets.UTF_8);
        Files.writeString(folder.resolve("bookmarks.json"), plain);
        DocumentBookmarkLibrary lib = open();
        Node.Folder first = now(lib).folders().get(0);
        lib.updateFolder(first.id(), first.title(), parent(lib, first.id()), List.of(made("Exposure", "text")), lib.version(first.id()));
        assertTrue(document().startsWith("{\n  \"format\": \"juranometria-bookmarks\",\n  \"version\": 2,\n"));
        assertEquals(BookmarkDocument.read(plain) instanceof BookmarkDocument.Usable u ? u.library().bookmarks() : null,
                now(lib).bookmarks(), "every bookmark as it was");
        assertEquals(plain, Files.readString(folder.resolve("bookmarks.json.bak")), "the library before is the backup");
        lib.updateFolder(first.id(), first.title(), parent(lib, first.id()), List.of(), lib.version(first.id()));
        assertTrue(now(lib).fields().isEmpty());
        assertTrue(document().contains("\"version\": 2,"), "the format is never lowered");
        assertEquals(2, now(open()).format());
    }

    private static String parent(BookmarkLibrary lib, String id) {
        return TreeBookmarkLibrary.parentOf(now(lib), id);
    }

    @Test
    void exportAndRestoreAreExactInBothFormatsAndDirections() throws Exception {
        Session s = session();
        s.lib().move(s.bookmark(), BookmarkLibrary.ROOT, 9);
        String fielded = document();
        Path out = folder.resolve("fields-export.json");
        s.lib().exportTo(out);
        assertEquals(fielded, Files.readString(out));
        assertEquals(new BookmarkLibrary.RestoreSummary.Restorable(1, 2, 0, "7.2.0-test"), s.lib().inspect(out));

        Path keptBefore = s.lib().restoreFrom(PLAIN);
        assertEquals(fielded, Files.readString(keptBefore), "what stood before the restore is kept");
        assertTrue(document().contains("\"version\": 1,"), "a restored format-1 library is format 1");
        assertEquals(8, now(s.lib()).bookmarks().size());
        s.lib().restoreFrom(out);
        assertEquals(fielded, document(), "fields, texts and labels, byte for byte");
    }

    @Test
    void theRuledExamplesReadAndWriteExactly() throws Exception {
        for (String name : List.of("library.json", "library-filter-removed.json")) {
            String text = Files.readString(EXAMPLES.resolve(name), StandardCharsets.UTF_8);
            Library library = assertInstanceOf(BookmarkDocument.Usable.class, BookmarkDocument.read(text)).library();
            assertEquals(List.of(), library.kept(), name);
            assertEquals(3, library.bookmarks().get(1).values().size(), name);
            assertEquals(text, BookmarkDocument.text(library), name);
        }
    }

    @Test
    void aLaterFieldTypeIsKeptAndADamagedFieldIsARecordNeedingAttention() throws Exception {
        String text = Files.readString(EXAMPLES.resolve("library.json"), StandardCharsets.UTF_8);
        String later = text.replaceFirst("\"type\": \"text\"", "\"type\": \"duration\"");
        Library read = ((BookmarkDocument.Usable) BookmarkDocument.read(later)).library();
        assertEquals(List.of(), read.kept());
        assertEquals("duration", read.folders().get(0).fields().get(1).type());
        assertEquals(later, BookmarkDocument.text(read));

        Library nameless = ((BookmarkDocument.Usable) BookmarkDocument.read(
                text.replaceFirst("\"name\": \"Exposure\"", "\"name\": \"\""))).library();
        assertEquals(List.of(List.of("a field without an id, a name and a type")),
                nameless.kept().stream().map(Node.Kept::reasons).toList());
        assertEquals(1, nameless.bookmarks().size(), "what is outside stays usable");
    }

    @Test
    void fieldsInAFormatOneDocumentStayUnknownAsTheyAlwaysWere() throws Exception {
        String claimed = Files.readString(EXAMPLES.resolve("library.json"), StandardCharsets.UTF_8)
                .replace("\"version\": 2", "\"version\": 1");
        Library library = ((BookmarkDocument.Usable) BookmarkDocument.read(claimed)).library();
        assertEquals(List.of(List.of("an unknown field \"fields\"")),
                library.kept().stream().map(Node.Kept::reasons).toList());
        assertEquals(claimed, BookmarkDocument.text(library), "and written back as read");
        assertFalse(claimed.contains("\"version\": 2"));
    }
}
