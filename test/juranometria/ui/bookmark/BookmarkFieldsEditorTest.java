package juranometria.ui.bookmark;

import java.awt.Component;
import java.awt.Container;
import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.FieldDefinition;
import juranometria.bookmark.FieldValue;
import juranometria.bookmark.InMemoryBookmarkLibrary;
import juranometria.bookmark.Library;
import juranometria.bookmark.LibraryState;
import juranometria.bookmark.Node;
import juranometria.bookmark.SavedView;
import juranometria.bookmark.Subject;
import juranometria.chart.ChartViewState;
import juranometria.chart.SkyPosition;
import juranometria.sky.Observer;
import juranometria.ui.language.InterfaceText;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Folder fields at the reader's hands (#752, ruled on #753): the bookmark
 * editor shows a folder's fields only where there are some, loses nothing
 * that was typed, tells fields of one name apart by their folders, and
 * opens only web addresses, only when pressed; the folder editor defines,
 * renames, removes and brings back.
 */
class BookmarkFieldsEditorTest {

    private static final InterfaceText EN = InterfaceText.forLanguage("en");
    private static final String ADDRESS = "https://example.org/images/ngc-6888.jpg";

    /** Records what would be opened. */
    private static final class Browser implements Links {
        final List<URI> opened = new ArrayList<>();
        boolean there = true;
        boolean takes = true;

        @Override
        public boolean available() {
            return there;
        }

        @Override
        public void open(URI address, Consumer<Boolean> taken) {
            opened.add(address);
            taken.accept(takes);
        }
    }

    private final InMemoryBookmarkLibrary library = new InMemoryBookmarkLibrary(Library.empty("t"));
    private final Browser browser = new Browser();
    private String imaging;
    private String december;
    private List<FieldDefinition> fields;

    private static BookmarkLibrary.FieldDraft made(String name, String type) {
        return new BookmarkLibrary.FieldDraft(Optional.empty(), name, type);
    }

    private void imagingFolder() throws Exception {
        imaging = library.addFolder(BookmarkLibrary.ROOT, 0, "Imaging");
        library.updateFolder(imaging, "Imaging", BookmarkLibrary.ROOT,
                List.of(made("Image link", "link"), made("Exposure", "text"), made("Filter", "text")), library.version(imaging));
        december = library.addFolder(imaging, 0, "December 2026");
        fields = folder(imaging).fields();
    }

    private Library now() {
        return ((LibraryState.Available) library.state()).library();
    }

    private Node.Folder folder(String id) {
        return (Node.Folder) now().find(id).orElseThrow();
    }

    private static BookmarkCapture.Proposal proposal() {
        return BookmarkCapture.propose(new ChartViewState(new SkyPosition(303.027292, 38.354944), 2.0, 8.0,
                null, null), List.of(), null, new Observer(59.913, 10.752, Instant.parse("2026-12-12T18:40:00Z")));
    }

    private AddBookmarkDialog.Content add() {
        return new AddBookmarkDialog.Content(EN, library, proposal(), Subject::id, "Crescent Nebula");
    }

    private AddBookmarkDialog.Content edit(String id, String parent) {
        return new AddBookmarkDialog.Content(EN, library, new AddBookmarkDialog.Editing(
                (Node.Bookmark) now().find(id).orElseThrow(), parent, proposal().view(), proposal()),
                Subject::id, browser);
    }

    private static void choose(AddBookmarkDialog.Content c, String folder) {
        for (int i = 0; i < c.folder.getItemCount(); i++) {
            if (c.folder.getItemAt(i).id().equals(folder)) {
                c.folder.setSelectedIndex(i);
                return;
            }
        }
        throw new AssertionError("no folder " + folder);
    }

    private String filled(String parent) throws Exception {
        return library.add(parent, 0, new BookmarkLibrary.Draft("Crescent Nebula", new SavedView(303, 38, 2),
                List.of(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                List.of(new FieldValue(fields.get(0).id(), ADDRESS), new FieldValue(fields.get(1).id(), "180 × 120 s"),
                        new FieldValue(fields.get(2).id(), "Hα + OIII"))));
    }

    private static List<String> labels(Container in) {
        List<String> out = new ArrayList<>();
        for (Component c : in.getComponents()) {
            if (c instanceof JLabel l) {
                out.add(l.getText());
            } else if (c instanceof Container inner) {
                out.addAll(labels(inner));
            }
        }
        return out;
    }

    /** Presses the nth button of a name among the folder editor's fields. */
    private static void press(FolderDialog.Content c, String name, int nth) {
        List<JButton> found = new ArrayList<>();
        for (Container in : List.of(c.fields, c.below)) {
            for (Component child : in.getComponents()) {
                if (child instanceof JButton b && b.getText().equals(name)) {
                    found.add(b);
                }
            }
        }
        found.get(nth).doClick();
    }

    private static void onEdt(Runnable run) throws Exception {
        SwingUtilities.invokeAndWait(run);
    }

    @Test
    void anOrdinaryBookmarkSeesNoFieldsAndAddsAsBefore() throws Exception {
        onEdt(() -> {
            int plain = add().getPreferredSize().height;
            try {
                imagingFolder();
            } catch (Exception e) {
                throw new AssertionError(e);
            }
            AddBookmarkDialog.Content c = add();
            assertFalse(c.fields.isVisible());
            assertEquals(plain, c.getPreferredSize().height, "not a point taller for fields elsewhere");
            c.add();
        });
        assertTrue(now().bookmarks().get(0).values().isEmpty());
    }

    @Test
    void whatWasTypedFollowsEveryChoiceOfFolder() throws Exception {
        imagingFolder();
        onEdt(() -> {
            AddBookmarkDialog.Content c = add();
            choose(c, december);
            assertTrue(c.fields.isVisible());
            assertEquals(List.of("Fields from Imaging", "Image link", "Exposure", "Filter"), labels(c.fields));
            c.fields.typed.get(fields.get(1).id()).setText("180 × 120 s");
            choose(c, BookmarkLibrary.ROOT);
            assertEquals(List.of("Also kept with this bookmark (not fields of this folder)", "Exposure"),
                    labels(c.fields));
            choose(c, imaging);
            assertEquals("180 × 120 s", c.fields.typed.get(fields.get(1).id()).getText());
            choose(c, BookmarkLibrary.ROOT);
            c.add();
        });
        assertEquals(List.of(new FieldValue(fields.get(1).id(), Optional.of(new FieldValue.Last("Exposure", "text")),
                "180 × 120 s")), now().bookmarks().get(0).values(), "saved with its label");
    }

    @Test
    void editingChangesOnlyWhatWasChanged() throws Exception {
        imagingFolder();
        String id = filled(december);
        library.update(id, new BookmarkLibrary.Draft("Crescent Nebula", new SavedView(303, 38, 2), List.of(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                List.of(new FieldValue(fields.get(0).id(), ADDRESS),
                        new FieldValue(fields.get(1).id(), "two\nlines"), new FieldValue(fields.get(2).id(), "Hα"))), library.version(id));
        onEdt(() -> {
            AddBookmarkDialog.Content c = edit(id, december);
            c.fields.typed.get(fields.get(2).id()).setText("  ");
            c.add();
        });
        assertEquals(List.of(ADDRESS, "two\nlines"), ((Node.Bookmark) now().find(id).orElseThrow()).values().stream()
                .map(FieldValue::value).toList(), "an emptied field is absent; one left alone is as stored");
    }

    @Test
    void keptTextGoesOnlyWhenItsOwnRemoveIsPressedAndSaved() throws Exception {
        imagingFolder();
        String id = filled(december);
        library.move(id, BookmarkLibrary.ROOT, 9);
        onEdt(() -> {
            AddBookmarkDialog.Content c = edit(id, BookmarkLibrary.ROOT);
            assertEquals(3, c.fields.removes.size());
            c.fields.removes.get(fields.get(1).id()).doClick();
            assertEquals(3, now().bookmarks().get(0).values().size(), "nothing is removed before Save");
            c.add();
        });
        assertEquals(List.of(ADDRESS, "Hα + OIII"),
                now().bookmarks().get(0).values().stream().map(FieldValue::value).toList());
    }

    @Test
    void fieldsOfOneNameAreToldApartByTheirFoldersAndKeepTheirOwnText() throws Exception {
        imagingFolder();
        library.updateFolder(december, "December 2026", imaging, List.of(made("filter", "text"), made("Image link", "link")), library.version(december));
        String inner = folder(december).fields().get(0).id();
        String id = filled(december);
        onEdt(() -> {
            AddBookmarkDialog.Content c = edit(id, december);
            assertEquals(List.of("Fields from Imaging", "Image link", "Exposure", "Filter",
                    "Fields from December 2026", "filter", "Image link"), labels(c.fields));
            assertEquals("Filter (Imaging)", c.fields.typed.get(fields.get(2).id()).getAccessibleContext().getAccessibleName());
            assertEquals("filter (December 2026)", c.fields.typed.get(inner).getAccessibleContext().getAccessibleName());
            assertEquals("Exposure", c.fields.typed.get(fields.get(1).id()).getAccessibleContext().getAccessibleName());
            assertEquals("", c.fields.typed.get(inner).getText(), "its own text, not the other's");
            c.fields.typed.get(inner).setText("SII");
            c.add();
            BookmarksPanel p = panel();
            p.select(id);
            assertTrue(p.details.getText().contains("Filter (Imaging): Hα + OIII"), p.details.getText());
            assertTrue(p.details.getText().contains("filter (December 2026): SII"), p.details.getText());
            assertTrue(p.details.getText().contains("Exposure: 180 × 120 s"), p.details.getText());
        });
        library.move(id, BookmarkLibrary.ROOT, 9);
        onEdt(() -> {
            AddBookmarkDialog.Content c = edit(id, BookmarkLibrary.ROOT);
            assertEquals(List.of("Also kept with this bookmark (not fields of this folder)", "Image link",
                    "Exposure", "Filter (Imaging)", "filter (December 2026)"), labels(c.fields),
                    "told apart when kept, too");
        });
    }

    @Test
    void foldersOfOneTitleOnThePathAreToldApartByTheWholePath() throws Exception {
        String outer = library.addFolder(BookmarkLibrary.ROOT, 0, "2026");
        String same = library.addFolder(outer, 0, "2026");
        library.updateFolder(outer, "2026", BookmarkLibrary.ROOT, List.of(made("Filter", "text")), library.version(outer));
        library.updateFolder(same, "2026", outer, List.of(made("Filter", "text")), library.version(same));
        assertEquals(List.of("Filter (Bookmarks ▸ 2026)", "Filter (Bookmarks ▸ 2026 ▸ 2026)"),
                FolderFields.in(now(), same, "Bookmarks").stream().map(FolderFields.InReach::named).toList());
    }

    private BookmarksPanel panel() {
        BookmarksPanel p = new BookmarksPanel(EN, library, new BookmarksPanel.Host() {
            @Override
            public BookmarkOpener.Report open(Node.Bookmark bookmark) {
                throw new AssertionError("a link is not the bookmark");
            }

            @Override
            public BookmarkCapture.Proposal now() {
                throw new AssertionError();
            }
        }, Subject::id);
        p.links = browser;
        return p;
    }

    @Test
    void onlyAWebAddressIsOpenedAndOnlyWhenPressed() throws Exception {
        for (String no : List.of("", "ngc-6888.jpg", "file:///etc/hosts", "javascript:alert(1)", "https://",
                "http:example.org", "https://example.org/a b", "mailto:a@example.org", "/Users/me/image.png")) {
            assertTrue(Links.address(no).isEmpty(), no);
        }
        assertEquals(ADDRESS, Links.address("  " + ADDRESS + " ").orElseThrow().toString());
        assertTrue(Links.address("HTTP://example.org/ø?a=1#b").isPresent());

        imagingFolder();
        String id = filled(december);
        onEdt(() -> {
            AddBookmarkDialog.Content c = edit(id, december);
            JButton open = c.fields.opens.get(fields.get(0).id());
            assertTrue(open.isEnabled());
            assertEquals(List.of(), browser.opened, "showing opens nothing");
            open.doClick();
            assertEquals(List.of(URI.create(ADDRESS)), browser.opened);
            c.fields.typed.get(fields.get(0).id()).setText("on the shelf");
            assertFalse(open.isEnabled());
            assertEquals(EN.say("bookmark.fields.open.notAddress.hover"), open.getToolTipText());
            c.add();
        });
        assertEquals("on the shelf", now().bookmarks().get(0).values().get(0).value(), "any text is kept");
    }

    @Test
    void theDetailsOfferEachLinkAndSayWhenTheBrowserRefuses() throws Exception {
        imagingFolder();
        String id = filled(december);
        onEdt(() -> {
            BookmarksPanel p = panel();
            p.select(id);
            assertEquals(1, p.linkRow.getComponentCount());
            JButton open = (JButton) ((Container) p.linkRow.getComponent(0)).getComponent(0);
            assertEquals("Open Image link", open.getText());
            browser.takes = false;
            open.doClick();
            assertEquals(List.of(URI.create(ADDRESS)), browser.opened);
            assertEquals(EN.say("bookmark.fields.open.failed"),
                    p.message.getAccessibleContext().getAccessibleName());
            browser.there = false;
            p.select(imaging);
            assertEquals(0, p.linkRow.getComponentCount());
            assertTrue(p.details.getText().contains("Fields: Image link, Exposure, Filter"));
            p.select(id);
            assertFalse(((JButton) ((Container) p.linkRow.getComponent(0)).getComponent(0)).isEnabled());
        });
        library.move(id, BookmarkLibrary.ROOT, 9);
        onEdt(() -> {
            BookmarksPanel p = panel();
            p.select(id);
            assertTrue(p.details.getText().contains("Also kept: Filter: Hα + OIII"), p.details.getText());
        });
    }

    @Test
    void theFolderEditorDefinesRenamesRemovesAndBringsBack() throws Exception {
        String own = library.addFolder(BookmarkLibrary.ROOT, 0, "Imaging");
        onEdt(() -> {
            FolderDialog.Content c = new FolderDialog.Content(EN, library, folder(own));
            assertFalse(labels(c).stream().anyMatch(l -> l.contains("7.1 or earlier")), "nothing changes yet");
            c.addField.doClick();
            assertTrue(labels(c).stream().anyMatch(l -> l.contains("7.1 or earlier")), "the first field says so");
            c.typeName(0, "Exposure");
            c.addField.doClick();
            c.typeName(1, "exposure");
            c.save();
            assertEquals(EN.say("bookmark.refused.fieldTwice", "exposure"), c.status.getText());
            assertTrue(folder(own).fields().isEmpty(), "refused: nothing saved");
            c.typeName(1, "Image link");
            c.chooseType(1, "link");
            press(c, "Up", 1);
            c.addField.doClick();
            c.save();
        });
        List<FieldDefinition> first = folder(own).fields();
        assertEquals(List.of("Image link:link", "Exposure:text"),
                first.stream().map(d -> d.name() + ":" + d.type()).toList(), "in order; an untouched new row is nothing");
        library.add(own, 0, new BookmarkLibrary.Draft("A", new SavedView(1, 2, 8), List.of(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(),
                List.of(new FieldValue(first.get(1).id(), "60 s"))));
        onEdt(() -> {
            FolderDialog.Content c = new FolderDialog.Content(EN, library, folder(own));
            assertFalse(labels(c).stream().anyMatch(l -> l.contains("7.1 or earlier")), "said once, at the change");
            press(c, "Remove", 1);
            assertTrue(labels(c).contains("Not a field now: Exposure (Text), kept by 1 bookmark"), labels(c).toString());
            c.save();
        });
        assertEquals(1, folder(own).fields().size());
        onEdt(() -> {
            FolderDialog.Content c = new FolderDialog.Content(EN, library, folder(own));
            press(c, "Bring Back", 0);
            c.save();
        });
        assertEquals(first, folder(own).fields(), "the same field, not a new one");
        assertTrue(now().bookmarks().get(0).values().get(0).last().isEmpty());
    }

    @Test
    void aLaterTypeIsShownByItsWordAndLeftAlone() throws Exception {
        String own = library.addFolder(BookmarkLibrary.ROOT, 0, "Imaging");
        library.updateFolder(own, "Imaging", BookmarkLibrary.ROOT, List.of(made("Exposure", "duration")), library.version(own));
        onEdt(() -> {
            FolderDialog.Content c = new FolderDialog.Content(EN, library, folder(own));
            c.typeName(0, "Integration");
            c.save();
        });
        assertEquals("duration", folder(own).fields().get(0).type());
    }
}
