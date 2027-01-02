package juranometria.ui.bookmark;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingUtilities;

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
import juranometria.bookmark.ObservedObject;
import juranometria.bookmark.Place;
import juranometria.bookmark.SavedView;
import juranometria.bookmark.Subject;
import juranometria.ui.language.InterfaceText;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Objects inside an observation on the Bookmarks tab, in the folder table
 * and in their editor (#766, ruled on #765): an observation opens like a
 * folder; an object's details say what is the observation's; it opens at
 * the observation's time and place in its own view; deleting an observation
 * names its objects; the table keeps one row per observation until *Show
 * objects* is ticked; a field left empty stores nothing.
 */
class ObservedObjectsUiTest {

    private static final InterfaceText EN = InterfaceText.forLanguage("en");
    private static final Subject M13 = new Subject(Subject.Kind.DEEP_SKY, "NGC 6205");
    private static final Subject NGC6207 = new Subject(Subject.Kind.DEEP_SKY, "NGC 6207");
    private static final Subject IC4617 = new Subject(Subject.Kind.DEEP_SKY, "IC 4617");
    private static final Instant SEEN = Instant.parse("2027-05-14T22:30:00Z");
    private static final Place HOME = new Place(59.913, 10.752);
    private static final String PHOTO = "https://example.org/images/m13-wide.jpg";

    private final InMemoryBookmarkLibrary library = new InMemoryBookmarkLibrary(Library.empty("t"));
    private final List<Node.Bookmark> opened = new ArrayList<>();
    private final List<String> asked = new ArrayList<>();
    private String imaging;
    private String link;
    private String notes;
    private String m13;
    private String galaxy;
    private String smudge;
    private String plain;
    private String earlier;

    private final BookmarkCapture.Proposal chartNow = new BookmarkCapture.Proposal(new SavedView(250.08, 36.83, 1),
            List.of(NGC6207, IC4617), Optional.of(NGC6207), Instant.parse("2027-06-01T10:00:00Z"), false,
            new Place(60.5, 9.1));

    private Library now() {
        return ((LibraryState.Available) library.state()).library();
    }

    private Node.Bookmark observation() {
        return (Node.Bookmark) now().find(m13).orElseThrow();
    }

    @BeforeEach
    void oneObservationOfM13WithAPhotoLinkAndTwoObjects() throws Exception {
        imaging = library.addFolder(BookmarkLibrary.ROOT, 0, "Imaging");
        library.updateFolder(imaging, "Imaging", BookmarkLibrary.ROOT, List.of(
                new BookmarkLibrary.FieldDraft(Optional.empty(), "Image link", FieldDefinition.LINK),
                new BookmarkLibrary.FieldDraft(Optional.empty(), "Notes on object", FieldDefinition.TEXT)), library.version(imaging));
        List<FieldDefinition> fields = ((Node.Folder) now().find(imaging).orElseThrow()).fields();
        link = fields.get(0).id();
        notes = fields.get(1).id();
        m13 = library.add(imaging, 0, new BookmarkLibrary.Draft("M 13, wide field", new SavedView(250.42, 36.46, 2),
                List.of(M13), Optional.of(M13), Optional.of(new ChartTime(SEEN, ChartTime.Purpose.OBSERVATION)),
                Optional.of(HOME), Optional.empty(), List.of(new FieldValue(link, PHOTO))));
        galaxy = library.addObject(m13, 0, new BookmarkLibrary.ObjectDraft("The little galaxy",
                new SavedView(250.08, 36.83, 1), Optional.of(NGC6207), Optional.of("Edge-on, easy"),
                List.of(new FieldValue(notes, "spindle"))));
        smudge = library.addObject(m13, 1, new BookmarkLibrary.ObjectDraft("A faint smudge",
                new SavedView(250.0, 36.2, 1), Optional.empty(), Optional.empty(), List.of()));
        earlier = library.add(imaging, 1, new BookmarkLibrary.Draft("Andromeda, wide", new SavedView(10.7, 41.3, 8),
                List.of(), Optional.empty(),
                Optional.of(new ChartTime(Instant.parse("2026-11-02T20:56:00Z"), ChartTime.Purpose.OBSERVATION)),
                Optional.empty(), Optional.empty(), List.of()));
        plain = library.add(imaging, 2, new BookmarkLibrary.Draft("Crescent, to frame", new SavedView(303, 38.35, 2),
                List.of(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), List.of()));
    }

    private BookmarksPanel panel() {
        BookmarksPanel p = new BookmarksPanel(EN, library, new BookmarksPanel.Host() {
            @Override
            public BookmarkOpener.Report open(Node.Bookmark bookmark) {
                opened.add(bookmark);
                return new BookmarkOpener.Report(List.of(), bookmark.primary().isPresent(), false, List.of());
            }

            @Override
            public BookmarkCapture.Proposal now() {
                return chartNow;
            }
        }, Subject::id);
        p.asker = (parent, question, title, options) -> {
            asked.add(question);
            return 0;
        };
        return p;
    }

    private static List<String> rows(BookmarksPanel p) {
        List<String> out = new ArrayList<>();
        for (int row = 0; row < p.tree.getRowCount(); row++) {
            Object node = ((javax.swing.tree.DefaultMutableTreeNode)
                    p.tree.getPathForRow(row).getLastPathComponent()).getUserObject();
            out.add(node instanceof Node.Folder f ? f.title() + "/"
                    : node instanceof Node.Bookmark b ? b.title()
                    : node instanceof Library.Held h ? "- " + h.object().title() : String.valueOf(node));
        }
        return out;
    }

    private static List<String> column(FolderTable.Content c, String heading) {
        for (int col = 0; col < c.table.getColumnCount(); col++) {
            if (c.table.getColumnName(col).equals(heading)) {
                List<String> out = new ArrayList<>();
                for (int row = 0; row < c.table.getRowCount(); row++) {
                    out.add(String.valueOf(c.table.getValueAt(row, col)));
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

    @Test
    void anObservationOpensLikeAFolderAndAnObjectsDetailsSayWhatIsTheObservations() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            BookmarksPanel p = panel();
            assertEquals(List.of("Bookmarks", "Imaging/", "M 13, wide field", "- The little galaxy",
                    "- A faint smudge", "Andromeda, wide", "Crescent, to frame"), rows(p));

            p.select(m13);
            assertTrue(p.addObject.isEnabled(), "an observation with a place takes objects");
            assertTrue(p.details.getText().contains("Objects bookmarked in this observation: 2"));
            p.select(earlier);
            assertFalse(p.addObject.isEnabled(), "an observation without a place does not");
            p.select(plain);
            assertFalse(p.addObject.isEnabled());

            p.select(galaxy);
            String details = p.details.getText();
            assertTrue(details.startsWith("The little galaxy\nIn the observation: M 13, wide field\n"
                    + "Object: NGC 6207\n"), details);
            assertTrue(details.contains("Observation time: 2027-05-14 22:30:00 UTC (the observation's)"), details);
            assertTrue(details.contains("Place: latitude 59.913°, longitude 10.752° east (the observation's)"));
            assertTrue(details.contains("Image link: " + PHOTO + " (the observation's)"), details);
            assertTrue(details.contains("Notes on object: spindle\n"), "its own text is not marked");
            assertTrue(details.endsWith("Edge-on, easy"));
            assertEquals(1, p.linkRow.getComponentCount(), "the observation's image opens from its object");
            assertTrue(p.open.isEnabled() && p.edit.isEnabled() && p.delete.isEnabled());
            assertFalse(p.addObject.isEnabled(), "one level: an object holds nothing");

            p.select(smudge);
            assertTrue(p.details.getText().contains("No object: marked by its view alone"));
        });
    }

    @Test
    void anObjectOpensAtItsObservationsTimeAndPlaceInItsOwnViewWithOnlyItsTarget() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            BookmarksPanel p = panel();
            p.select(galaxy);
            p.openChosen();
            Node.Bookmark as = opened.get(0);
            assertEquals(galaxy, as.id());
            assertEquals(SEEN, as.time().orElseThrow().instant());
            assertEquals(Optional.of(HOME), as.place());
            assertEquals(new SavedView(250.08, 36.83, 1), as.view());
            assertEquals(List.of(NGC6207), as.subjects());
            assertEquals(Optional.of(NGC6207), as.primary());
            assertTrue(p.message.getAccessibleContext().getAccessibleName().contains("main object selected"));
        });
    }

    @Test
    void objectsAreReorderedAndDeletedInsideTheirObservationAndAnObservationsDeletionNamesThem() throws Exception {
        BookmarksPanel[] made = new BookmarksPanel[1];
        SwingUtilities.invokeAndWait(() -> {
            made[0] = panel();
            made[0].select(galaxy);
            made[0].shift(1);
        });
        assertEquals(List.of(smudge, galaxy), observation().objects().stream().map(ObservedObject::id).toList());
        SwingUtilities.invokeAndWait(() -> {
            made[0].rebuild();
            made[0].select(galaxy);
            made[0].shift(1);
            made[0].select(smudge);
            made[0].deleteChosen();
        });
        assertEquals("Delete the object A faint smudge from the observation M 13, wide field?", asked.get(0));
        assertEquals(List.of(galaxy), observation().objects().stream().map(ObservedObject::id).toList());

        SwingUtilities.invokeAndWait(() -> {
            made[0].rebuild();
            made[0].asker = (parent, question, title, options) -> {
                asked.add(question);
                assertEquals("Delete the observation and its objects", options[0]);
                return 1;
            };
            made[0].select(m13);
            made[0].deleteChosen();
        });
        assertEquals("Delete the observation M 13, wide field and the 1 object bookmarked in it? "
                + "They are deleted together.", asked.get(1));
        assertEquals(1, now().objects(), "Cancel deletes nothing");
        SwingUtilities.invokeAndWait(() -> {
            made[0].asker = (parent, question, title, options) -> 0;
            made[0].deleteChosen();
        });
        assertTrue(now().find(m13).isEmpty());
        assertEquals(0, now().objects(), "the observation and its objects go together");
    }

    @Test
    void theTableKeepsOneRowPerObservationUntilShowObjectsIsTicked() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            BookmarksPanel p = panel();
            FolderTable.Settings settings = new FolderTable.Settings();
            FolderTable.Content c = new FolderTable.Content(EN, library, imaging, p.tableSource(), Subject::id,
                    Links.system(), settings);
            assertFalse(c.showObjects.isSelected(), "off at first");
            assertEquals(List.of("M 13, wide field", "Andromeda, wide", "Crescent, to frame"), column(c, "Title"));
            assertFalse(headings(c).contains("In observation"));
            assertEquals("Imaging: 3 bookmarks in this folder and the folders inside it", c.head.getText());

            c.showObjects(true);
            assertTrue(settings.objects, "kept for the session with the folder's other choices");
            assertEquals(List.of("Title", "In observation", "Time (UTC)", "Time is", "Folder", "Main object",
                    "Image link", "Notes on object"), headings(c));
            assertEquals(List.of("M 13, wide field", "The little galaxy", "A faint smudge", "Andromeda, wide",
                    "Crescent, to frame"), column(c, "Title"), "each observation's objects directly beneath it");
            assertEquals(List.of("", "M 13, wide field", "M 13, wide field", "", ""), column(c, "In observation"));
            assertEquals(List.of("NGC 6205", "NGC 6207", "", "", ""), column(c, "Main object"));
            assertEquals(List.of(PHOTO, PHOTO, PHOTO, "", ""), column(c, "Image link"),
                    "the observation's text shows through");
            assertEquals(List.of("", "spindle", "", "", ""), column(c, "Notes on object"));
            assertEquals("Imaging: 3 bookmarks and 2 objects inside observations, in this folder and the folders "
                    + "inside it", c.head.getText());

            // Sorted by another column, an object is a row among the others; the column says where it belongs.
            c.sorter.setSortKeys(List.of(new RowSorter.SortKey(
                    c.table.convertColumnIndexToModel(headings(c).indexOf("Title")), SortOrder.ASCENDING)));
            assertEquals(List.of("A faint smudge", "Andromeda, wide", "Crescent, to frame", "M 13, wide field",
                    "The little galaxy"), column(c, "Title"));
            assertEquals(List.of("M 13, wide field", "", "", "", "M 13, wide field"), column(c, "In observation"));

            c.select(galaxy);
            assertTrue(c.details.getText().contains("In the observation: M 13, wide field"));
            assertEquals(1, c.linkRow.getComponentCount());
            c.yields = () -> false;
            c.openChosen();
            assertEquals(galaxy, opened.get(0).id());
            assertEquals(SEEN, opened.get(0).time().orElseThrow().instant());

            c.showObjects(false);
            assertEquals(3, c.table.getRowCount());
            assertFalse(headings(c).contains("In observation"));
            c.close();
        });
    }

    @Test
    void addObjectProposesTheChartsSelectionAndViewAndAnEmptyFieldStoresNothing() throws Exception {
        ObjectDialog.Content[] made = new ObjectDialog.Content[1];
        SwingUtilities.invokeAndWait(() -> {
            ObjectDialog.Content d = new ObjectDialog.Content(EN, library, observation(), imaging,
                    Optional.empty(), chartNow, Subject::id, Links.system());
            made[0] = d;
            assertEquals("NGC 6207", d.title.getText(), "the selection's lead is proposed");
            assertEquals(3, d.target.getItemCount(), "the two selected objects, and none");
            assertEquals("", d.fields.typed.get(link).getText(), "the observation's text is shown, not typed");
            BookmarkLibrary.ObjectDraft draft = d.draft();
            assertEquals(Optional.of(NGC6207), draft.target());
            assertEquals(chartNow.view(), draft.view(), "the view is the chart's when the object is added");
            assertTrue(draft.values().isEmpty(), "a field left empty stores nothing");

            d.target.setSelectedItem(IC4617);
            assertEquals("IC 4617", d.title.getText(), "a title nobody typed follows the object");
            d.title.setText("My own words");
            d.target.setSelectedIndex(2);
            assertEquals("My own words", d.title.getText(), "a typed title is never replaced");
            assertTrue(d.draft().target().isEmpty(), "none: marked by its view alone");

            d.title.setText("  ");
            d.save();
            assertEquals("An object needs a title.", d.status.getText());
            d.title.setText("Propeller");
            d.fields.typed.get(notes).setText("dark lanes");
            d.save();
        });
        assertEquals(List.of("The little galaxy", "A faint smudge", "Propeller"),
                observation().objects().stream().map(ObservedObject::title).toList());
        ObservedObject added = observation().objects().get(2);
        assertEquals(added.id(), made[0].savedId);
        assertEquals(List.of(new FieldValue(notes, "dark lanes")), added.values());

        SwingUtilities.invokeAndWait(() -> {
            Library.Held held = now().object(galaxy).orElseThrow();
            ObjectDialog.Content e = new ObjectDialog.Content(EN, library, held.observation(), imaging,
                    Optional.of(held.object()), chartNow, Subject::id, Links.system());
            assertEquals(NGC6207, e.target.getSelectedItem());
            assertEquals(new SavedView(250.08, 36.83, 1), e.draft().view(), "an edit keeps the saved view");
            e.currentView.setSelected(true);
            assertEquals(chartNow.view(), e.draft().view());
            e.currentView.setSelected(false);
            e.note.setText("");
            e.save();
        });
        ObservedObject edited = now().object(galaxy).orElseThrow().object();
        assertTrue(edited.note().isEmpty());
        assertEquals(List.of(new FieldValue(notes, "spindle")), edited.values(), "untouched text is kept as stored");
    }

    @Test
    void anObservationThatHoldsObjectsKeepsItsTimeAndPlaceInItsEditorAndBothCanBeCorrected() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            AddBookmarkDialog.Content e = new AddBookmarkDialog.Content(EN, library,
                    new AddBookmarkDialog.Editing(observation(), imaging, chartNow.view(), chartNow), Subject::id);
            assertTrue(e.time.isSelected() && !e.time.isEnabled(), "the time is held");
            assertTrue(e.place.isSelected() && !e.place.isEnabled(), "the place is held");
            assertTrue(e.observation.isSelected() && !e.observation.isEnabled() && !e.event.isEnabled());
            assertTrue(e.instant.isEnabled(), "the instant itself can be corrected");
            e.instant.setText("2027-05-14 23:05:00");
            e.placeNow.setSelected(true);
            e.add();
        });
        Library.Held held = now().object(galaxy).orElseThrow();
        Node.Bookmark as = held.object().opening(held.observation());
        assertEquals(Instant.parse("2027-05-14T23:05:00Z"), as.time().orElseThrow().instant());
        assertEquals(Optional.of(new Place(60.5, 9.1)), as.place(), "its objects open at the new place");
        assertEquals(2, observation().objects().size(), "the edit keeps the objects");

        SwingUtilities.invokeAndWait(() -> {
            Node.Bookmark other = (Node.Bookmark) now().find(earlier).orElseThrow();
            AddBookmarkDialog.Content e = new AddBookmarkDialog.Content(EN, library,
                    new AddBookmarkDialog.Editing(other, imaging, chartNow.view(), chartNow), Subject::id);
            assertTrue(e.time.isEnabled() && e.place.isEnabled(), "a bookmark without objects is edited as before");
            assertTrue(e.placeNow.getParent() == null, "and is not offered the chart's place");
        });
    }
}
