package juranometria.ui.bookmark;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JMenuItem;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingUtilities;
import javax.swing.tree.TreePath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.ChartTime;
import juranometria.bookmark.FieldDefinition;
import juranometria.bookmark.FieldValue;
import juranometria.bookmark.InMemoryBookmarkLibrary;
import juranometria.bookmark.Library;
import juranometria.bookmark.LibraryState;
import juranometria.bookmark.Node;
import juranometria.bookmark.SavedView;
import juranometria.bookmark.Subject;
import juranometria.ui.language.InterfaceText;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The folder table (#758, ruled on #757): every bookmark of the subtree
 * as a row, newest first and untimed last; the folder's fields as
 * columns and the inner folders' fields on request; sorting that reads
 * numbers in text and keeps blanks last; rows that never move the chart;
 * copying what is shown; and a library it follows and never writes.
 */
class FolderTableTest {

    private static final InterfaceText EN = InterfaceText.forLanguage("en");
    private static final String ADDRESS = "https://example.org/images/ngc-6888.jpg";

    private final InMemoryBookmarkLibrary library = new InMemoryBookmarkLibrary(Library.empty("t"));
    private final List<URI> browsed = new ArrayList<>();
    private final List<String> opened = new ArrayList<>();
    private final List<String> copied = new ArrayList<>();
    private String imaging;
    private String december;
    private String mosaics;
    private String link;
    private String exposure;
    private String filter;
    private String innerFilter;
    private String panel;
    private String crescent;

    private final Links browser = new Links() {
        @Override
        public boolean available() {
            return true;
        }

        @Override
        public void open(URI address, Consumer<Boolean> taken) {
            browsed.add(address);
            taken.accept(true);
        }
    };

    private static BookmarkLibrary.FieldDraft made(String name, String type) {
        return new BookmarkLibrary.FieldDraft(Optional.empty(), name, type);
    }

    private Library now() {
        return ((LibraryState.Available) library.state()).library();
    }

    private String fieldId(String folder, String name) {
        return ((Node.Folder) now().find(folder).orElseThrow()).fields().stream()
                .filter(f -> f.name().equals(name)).findFirst().orElseThrow().id();
    }

    private String add(String folder, String title, String time, ChartTime.Purpose purpose, FieldValue... values)
            throws Exception {
        Subject main = new Subject(Subject.Kind.DEEP_SKY, title.split(",")[0]);
        return library.add(folder, Integer.MAX_VALUE, new BookmarkLibrary.Draft(title,
                new SavedView(300, 38, 8, false), List.of(main), Optional.of(main),
                time == null ? Optional.empty() : Optional.of(new ChartTime(Instant.parse(time), purpose)),
                Optional.empty(), Optional.empty(), List.of(values)));
    }

    @BeforeEach
    void anImagingLibrary() throws Exception {
        imaging = library.addFolder(BookmarkLibrary.ROOT, 0, "Imaging");
        library.updateFolder(imaging, "Imaging", BookmarkLibrary.ROOT, List.of(
                made("Image link", FieldDefinition.LINK), made("Exposure", FieldDefinition.TEXT),
                made("Filter", FieldDefinition.TEXT)), library.version(imaging));
        december = library.addFolder(imaging, 0, "December 2026");
        library.updateFolder(december, "December 2026", imaging, List.of(made("Filter", FieldDefinition.TEXT)), library.version(december));
        mosaics = library.addFolder(imaging, 1, "Mosaics");
        library.updateFolder(mosaics, "Mosaics", imaging, List.of(made("Panel", FieldDefinition.TEXT)), library.version(mosaics));
        link = fieldId(imaging, "Image link");
        exposure = fieldId(imaging, "Exposure");
        filter = fieldId(imaging, "Filter");
        innerFilter = fieldId(december, "Filter");
        panel = fieldId(mosaics, "Panel");
        ChartTime.Purpose seen = ChartTime.Purpose.OBSERVATION;
        crescent = add(december, "Crescent, first light", "2026-12-12T18:40:10Z", seen,
                new FieldValue(link, ADDRESS), new FieldValue(exposure, "180 \u00d7 120 s"),
                new FieldValue(filter, "H\u03b1 + OIII"), new FieldValue(innerFilter, "L-eXtreme"));
        add(december, "Heart, to frame", null, null, new FieldValue(filter, "H\u03b1"));
        add(mosaics, "Veil, panel 1", "2026-10-18T21:05:00Z", seen,
                new FieldValue(exposure, "90"), new FieldValue(panel, "1 of 4"));
        add(imaging, "Andromeda, wide", "2026-11-02T20:56:00Z", seen, new FieldValue(exposure, "240"));
        add(imaging, "Pleiades, occultation", "2026-12-24T19:32:00Z", ChartTime.Purpose.EVENT);
        add(imaging, "Triangulum, tests", "2026-12-12T18:40:50Z", seen, new FieldValue(exposure, "20"));
        add(BookmarkLibrary.ROOT, "Elsewhere", null, null);
    }

    private static void onEdt(Runnable run) throws Exception {
        SwingUtilities.invokeAndWait(run);
    }

    private BookmarksPanel panel() {
        BookmarksPanel p = new BookmarksPanel(EN, library, new BookmarksPanel.Host() {
            @Override
            public BookmarkOpener.Report open(Node.Bookmark bookmark) {
                opened.add(bookmark.title());
                return new BookmarkOpener.Report(List.of(), false, false, List.of());
            }

            @Override
            public BookmarkCapture.Proposal now() {
                throw new AssertionError();
            }
        }, Subject::id);
        p.links = browser;
        return p;
    }

    private FolderTable.Content table(BookmarksPanel p, String folder, FolderTable.Settings settings) {
        FolderTable.Content c = new FolderTable.Content(EN, library, folder, p.tableSource(), Subject::id,
                browser, settings);
        c.clipboard = copied::add;
        return c;
    }

    private static List<String> column(FolderTable.Content c, String heading) {
        for (int col = 0; col < c.table.getColumnCount(); col++) {
            if (c.table.getColumnName(col).equals(heading)) {
                List<String> out = new ArrayList<>();
                for (int row = 0; row < c.table.getRowCount(); row++) {
                    Object v = c.table.getValueAt(row, col);
                    out.add(v == null ? "" : v.toString());
                }
                return out;
            }
        }
        throw new AssertionError("no column " + heading);
    }

    private static List<String> headings(FolderTable.Content c) {
        List<String> out = new ArrayList<>();
        for (int col = 0; col < c.table.getColumnCount(); col++) {
            out.add(c.table.getColumnName(col));
        }
        return out;
    }

    private static void sort(FolderTable.Content c, String heading, SortOrder order) {
        c.sorter.setSortKeys(List.of(new RowSorter.SortKey(
                c.table.convertColumnIndexToModel(headings(c).indexOf(heading)), order)));
    }

    private static List<JButton> buttons(Container in) {
        List<JButton> out = new ArrayList<>();
        for (Component k : in.getComponents()) {
            if (k instanceof JButton b) {
                out.add(b);
            } else if (k instanceof Container inner) {
                out.addAll(buttons(inner));
            }
        }
        return out;
    }

    @Test
    void digitRunsAreReadAsNumbersAndTheRestAsText() {
        List<String> values = new ArrayList<>(List.of("240", "20", "180", "90", "60"));
        values.sort(NaturalOrder.INSTANCE);
        assertEquals(List.of("20", "60", "90", "180", "240"), values);

        // Text with numeric parts: part by part, and no total is computed.
        List<String> parts = new ArrayList<>(List.of("42 \u00d7 120 s", "180 \u00d7 120 s", "42 \u00d7 30 s", "5 \u00d7 600 s"));
        parts.sort(NaturalOrder.INSTANCE);
        assertEquals(List.of("5 \u00d7 600 s", "42 \u00d7 30 s", "42 \u00d7 120 s", "180 \u00d7 120 s"), parts);

        assertTrue(NaturalOrder.INSTANCE.compare("h\u03b1", "OIII") < 0, "letters without regard to case");
        // Equal as numbers, still one order, the same whichever way they are asked.
        assertTrue(NaturalOrder.INSTANCE.compare("007", "7") != 0);
        assertEquals(-NaturalOrder.INSTANCE.compare("007", "7"), NaturalOrder.INSTANCE.compare("7", "007"));
        assertEquals(0, NaturalOrder.INSTANCE.compare("20", "20"));
    }

    @Test
    void everyBookmarkOfTheSubtreeIsARowNewestFirstUntimedLast() throws Exception {
        onEdt(() -> {
            FolderTable.Content c = table(panel(), imaging, new FolderTable.Settings());
            assertEquals(List.of("Pleiades, occultation", "Triangulum, tests", "Crescent, first light",
                    "Andromeda, wide", "Veil, panel 1", "Heart, to frame"), column(c, "Title"));
            // The same minute: the saved instant decides, not the text shown.
            assertEquals("2026-12-12T18:40:50Z", column(c, "Time (UTC)").get(1));
            assertEquals(List.of("Event", "Observation", "Observation", "Observation", "Observation", ""),
                    column(c, "Time is"));
            assertEquals(List.of("", "", "December 2026", "", "Mosaics", "December 2026"), column(c, "Folder"));
            assertEquals("Imaging: 6 bookmarks in this folder and the folders inside it", c.head.getText());
            assertEquals("Bookmarks in Imaging", c.title());
        });
    }

    @Test
    void theTimeIsShownToTheMinute() throws Exception {
        onEdt(() -> {
            FolderTable.Content c = table(panel(), imaging, new FolderTable.Settings());
            assertTrue(c.text(false, List.of(1)).contains("\t2026-12-12 18:40\t"), c.text(false, List.of(1)));
        });
    }

    @Test
    void theFoldersFieldsAreColumnsAndTheInnerFoldersFieldsAreOffered() throws Exception {
        onEdt(() -> {
            FolderTable.Content c = table(panel(), imaging, new FolderTable.Settings());
            assertEquals(List.of("Title", "Time (UTC)", "Time is", "Folder", "Main object",
                    "Image link", "Exposure", "Filter"), headings(c));
            assertEquals("2 more fields are defined in folders inside this one. Columns... shows them.",
                    c.more.getText());

            List<String> menu = new ArrayList<>();
            for (Component item : c.columnsMenu().getComponents()) {
                if (item instanceof JCheckBoxMenuItem box) {
                    menu.add((box.isSelected() ? "[x] " : "[ ] ") + box.getText());
                } else if (item instanceof JMenuItem plain) {
                    menu.add(plain.getText());
                }
            }
            assertEquals(List.of("[x] Time (UTC)", "[x] Time is", "[x] Folder", "[x] Main object",
                    "Fields of Imaging", "[x] Image link", "[x] Exposure", "[x] Filter",
                    "Fields of December 2026, inside this folder", "[ ] Filter",
                    "Fields of Mosaics, inside this folder", "[ ] Panel",
                    "Show the First Columns Again"), menu);

            // Two fields of one name, shown together: told apart by their folders, and still two columns.
            c.show("field:" + innerFilter, true);
            c.show("field:" + panel, true);
            assertEquals(List.of("Title", "Time (UTC)", "Time is", "Folder", "Main object", "Image link",
                    "Exposure", "Filter (Imaging)", "Filter (December 2026)", "Panel"), headings(c));
            assertEquals("H\u03b1 + OIII", column(c, "Filter (Imaging)").get(2));
            assertEquals("L-eXtreme", column(c, "Filter (December 2026)").get(2));
            assertEquals(" ", c.more.getText());

            // Title stays; another column can go for the session.
            c.show(FolderTable.Content.TITLE, false);
            c.show(FolderTable.Content.TIME_IS, false);
            assertEquals("Title", headings(c).get(0));
            assertFalse(headings(c).contains("Time is"));
        });
    }

    @Test
    void openedFromASubfolderTheInheritedFieldsAreThere() throws Exception {
        onEdt(() -> {
            FolderTable.Content c = table(panel(), december, new FolderTable.Settings());
            assertEquals(List.of("Title", "Time (UTC)", "Time is", "Folder", "Main object", "Image link",
                    "Exposure", "Filter (Imaging)", "Filter (December 2026)"), headings(c));
            assertEquals(List.of("Crescent, first light", "Heart, to frame"), column(c, "Title"));
            assertEquals(" ", c.more.getText());
        });
    }

    @Test
    void theWholeLibraryHasATableToo() throws Exception {
        onEdt(() -> {
            BookmarksPanel p = panel();
            assertFalse(p.table.isEnabled(), "nothing chosen");
            p.tree.setSelectionPath(new TreePath(p.tree.getModel().getRoot()));
            assertTrue(p.table.isEnabled());
            assertEquals(Optional.of(BookmarkLibrary.ROOT), p.tableFolder());
            p.select(imaging);
            assertEquals(Optional.of(imaging), p.tableFolder());
            p.select(crescent);
            assertFalse(p.table.isEnabled(), "a bookmark is not a folder");

            FolderTable.Content c = table(p, BookmarkLibrary.ROOT, new FolderTable.Settings());
            assertEquals(7, c.table.getRowCount());
            assertEquals("Bookmarks in Bookmarks", c.title());
            assertEquals(List.of("Title", "Time (UTC)", "Time is", "Folder", "Main object"), headings(c));
            assertTrue(column(c, "Folder").contains("Imaging \u25b8 December 2026"));
        });
    }

    @Test
    void sortingReadsNumbersAndKeepsBlanksLastBothWays() throws Exception {
        onEdt(() -> {
            FolderTable.Content c = table(panel(), imaging, new FolderTable.Settings());
            sort(c, "Exposure", SortOrder.ASCENDING);
            assertEquals(List.of("20", "90", "180 \u00d7 120 s", "240", "", ""), column(c, "Exposure"));
            // Ties keep the table's first order: the event before the untimed.
            assertEquals(List.of("Pleiades, occultation", "Heart, to frame"), column(c, "Title").subList(4, 6));
            sort(c, "Exposure", SortOrder.DESCENDING);
            assertEquals(List.of("240", "180 \u00d7 120 s", "90", "20", "", ""), column(c, "Exposure"));
            assertEquals(List.of("Pleiades, occultation", "Heart, to frame"), column(c, "Title").subList(4, 6));

            sort(c, "Time (UTC)", SortOrder.ASCENDING);
            assertEquals(List.of("Veil, panel 1", "Andromeda, wide", "Crescent, first light",
                    "Triangulum, tests", "Pleiades, occultation", "Heart, to frame"), column(c, "Title"));
        });
    }

    @Test
    void choosingARowShowsItsDetailsAndOpensNothing() throws Exception {
        onEdt(() -> {
            BookmarksPanel p = panel();
            FolderTable.Content c = table(p, imaging, new FolderTable.Settings());
            assertFalse(c.open.isEnabled());
            assertEquals("Choose a row to see what the bookmark holds.", c.details.getText());

            c.select(crescent);
            assertTrue(opened.isEmpty(), "choosing is not opening");
            assertTrue(browsed.isEmpty());
            assertEquals(p.describe(now().find(crescent).orElseThrow()), c.details.getText());
            assertTrue(c.details.getText().contains("Filter (December 2026): L-eXtreme"), c.details.getText());

            List<JButton> linkButtons = buttons(c.linkRow);
            assertEquals(List.of("Open Image link"), linkButtons.stream().map(JButton::getText).toList());
            linkButtons.get(0).doClick();
            assertEquals(List.of(URI.create(ADDRESS)), browsed);
            assertTrue(opened.isEmpty(), "a link is not the bookmark");

            c.open.doClick();
            assertEquals(List.of("Crescent, first light"), opened);
            assertEquals("Opened.", c.message.getAccessibleContext().getAccessibleName());
        });
    }

    /**
     * Found by hand on the #758 candidate: with Edit Folder open, coming back to the application by a click on
     * the table put the table in front of the dialog that blocked it, and nothing answered. The window order
     * itself is checked by hand (docs/manual-tests/758-folder-table.md); this holds the setting.
     */
    @Test
    void aBlockingDialogNeverBlocksTheTable() {
        assertEquals(Dialog.ModalExclusionType.APPLICATION_EXCLUDE, FolderTable.BESIDE_DIALOGS);
    }

    @Test
    void whileADialogBlocksTheApplicationTheTableLeavesTheChartAlone() throws Exception {
        onEdt(() -> {
            FolderTable.Content c = table(panel(), imaging, new FolderTable.Settings());
            c.select(crescent);
            c.yields = () -> true;
            c.openChosen();
            assertTrue(opened.isEmpty(), "the chart under an open dialog is not moved");

            c.yields = () -> false;
            c.openChosen();
            assertEquals(List.of("Crescent, first light"), opened);
        });
    }

    @Test
    void aKeptValueIsInTheDetailsAndIsNoColumn() throws Exception {
        library.updateFolder(imaging, "Imaging", BookmarkLibrary.ROOT, List.of(
                new BookmarkLibrary.FieldDraft(Optional.of(link), "Image link", FieldDefinition.LINK),
                new BookmarkLibrary.FieldDraft(Optional.of(filter), "Filter", FieldDefinition.TEXT)), library.version(imaging));
        onEdt(() -> {
            FolderTable.Content c = table(panel(), imaging, new FolderTable.Settings());
            assertFalse(headings(c).contains("Exposure"));
            c.select(crescent);
            assertTrue(c.details.getText().contains("Exposure"), c.details.getText());
            assertTrue(c.details.getText().contains("180 \u00d7 120 s"), c.details.getText());
        });
    }

    @Test
    void copyingTakesWhatIsShownInTheOrderShown() throws Exception {
        onEdt(() -> {
            FolderTable.Content c = table(panel(), imaging, new FolderTable.Settings());
            for (String gone : List.of(FolderTable.Content.TIME_IS, FolderTable.Content.FOLDER,
                    FolderTable.Content.MAIN, "field:" + link, "field:" + filter)) {
                c.show(gone, false);
            }
            c.table.moveColumn(2, 1);
            sort(c, "Exposure", SortOrder.ASCENDING);
            c.copyTable.doClick();
            assertEquals("Title\tExposure\tTime (UTC)\n"
                    + "Triangulum, tests\t20\t2026-12-12 18:40\n"
                    + "Veil, panel 1\t90\t2026-10-18 21:05\n"
                    + "Crescent, first light\t180 \u00d7 120 s\t2026-12-12 18:40\n"
                    + "Andromeda, wide\t240\t2026-11-02 20:56\n"
                    + "Pleiades, occultation\t\t2026-12-24 19:32\n"
                    + "Heart, to frame\t\t\n", copied.get(0));
            assertEquals("Headings and 6 rows copied.", c.message.getAccessibleContext().getAccessibleName());

            assertFalse(c.copyRow.isEnabled());
            c.select(crescent);
            c.copyRow.doClick();
            assertEquals("Crescent, first light\t180 \u00d7 120 s\t2026-12-12 18:40\n", copied.get(1));
        });
    }

    @Test
    void theTableFollowsTheLibraryAndKeepsTheChosenBookmark() throws Exception {
        FolderTable.Content[] made = new FolderTable.Content[1];
        Library before = now();
        onEdt(() -> {
            made[0] = table(panel(), imaging, new FolderTable.Settings());
            made[0].select(crescent);
        });
        assertEquals(before, now(), "the table writes nothing");

        Node.Bookmark b = (Node.Bookmark) now().find(crescent).orElseThrow();
        library.update(crescent, new BookmarkLibrary.Draft("Crescent, second night", b.view(), b.subjects(),
                b.primary(), Optional.of(new ChartTime(Instant.parse("2026-12-30T19:00:00Z"),
                        ChartTime.Purpose.OBSERVATION)), b.place(), b.note(), b.values()), library.version(crescent));
        onEdt(() -> { });
        onEdt(() -> {
            FolderTable.Content c = made[0];
            assertEquals("Crescent, second night", column(c, "Title").get(0), "newest first again");
            assertEquals(crescent, c.chosen().orElseThrow().bookmark().id());
            assertTrue(c.details.getText().startsWith("Crescent, second night"));
        });

        library.remove(crescent);
        onEdt(() -> { });
        onEdt(() -> {
            assertTrue(made[0].chosen().isEmpty());
            assertFalse(made[0].open.isEnabled());
            assertEquals(5, made[0].table.getRowCount());
        });

        library.removeFolder(imaging, BookmarkLibrary.Contents.DELETE);
        onEdt(() -> { });
        onEdt(() -> {
            assertEquals("The folder Imaging is no longer in the library.", made[0].head.getText());
            assertEquals(0, made[0].table.getRowCount());
            assertFalse(made[0].columns.isEnabled());
            made[0].close();
        });
    }

    @Test
    void whatWasArrangedLastsForTheSessionAndCanBePutBack() throws Exception {
        onEdt(() -> {
            BookmarksPanel p = panel();
            FolderTable.Settings settings = p.tableSettings(imaging);
            FolderTable.Content first = table(p, imaging, settings);
            first.show("field:" + panel, true);
            first.show(FolderTable.Content.MAIN, false);
            sort(first, "Exposure", SortOrder.ASCENDING);
            first.close();

            FolderTable.Content again = table(p, imaging, p.tableSettings(imaging));
            assertEquals(List.of("Title", "Time (UTC)", "Time is", "Folder", "Image link", "Exposure", "Filter",
                    "Panel"), headings(again));
            assertEquals("20", column(again, "Exposure").get(0));

            Component[] items = again.columnsMenu().getComponents();
            ((JMenuItem) items[items.length - 1]).doClick();
            assertEquals(List.of("Title", "Time (UTC)", "Time is", "Folder", "Main object", "Image link",
                    "Exposure", "Filter"), headings(again));
            assertEquals("Pleiades, occultation", column(again, "Title").get(0));
            // Another folder's table has its own arrangement.
            assertTrue(p.tableSettings(december) != settings);
        });
    }
}
