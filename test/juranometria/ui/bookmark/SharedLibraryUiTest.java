package juranometria.ui.bookmark;

import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.ChartTime;
import juranometria.bookmark.InMemoryBookmarkLibrary;
import juranometria.bookmark.Library;
import juranometria.bookmark.LibraryState;
import juranometria.bookmark.Node;
import juranometria.bookmark.ObservedObject;
import juranometria.bookmark.Place;
import juranometria.bookmark.SavedView;
import juranometria.bookmark.Subject;
import juranometria.bookmark.integration.IntegrationState;
import juranometria.bookmark.integration.IntegrationStore;
import juranometria.chart.ChartViewState;
import juranometria.chart.SkyPosition;
import juranometria.sky.Observer;
import juranometria.ui.language.InterfaceText;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The application's side of a library two programs use (#783 rulings 3
 * and 7, built in #781): a dialog whose entry changed after it was opened
 * says so, keeps the draft, shows the entry as it now is, and replaces it
 * only on the reader's word; and the owner's switch for the integration
 * is off until turned on, and is kept where the adapter reads it.
 */
class SharedLibraryUiTest {

    private static final InterfaceText EN = InterfaceText.forLanguage("en");
    private static final Instant NIGHT = Instant.parse("2026-12-29T19:42:10Z");

    private final InMemoryBookmarkLibrary library = new InMemoryBookmarkLibrary(Library.empty("t"));
    /** The answers the reader gives, in order; and what they were asked. */
    private final List<Integer> answers = new ArrayList<>();
    private final List<String> asked = new ArrayList<>();
    private int saves;

    @BeforeEach
    void answer() {
        StaleEditNotice.asker = (parent, message, title, options) -> {
            asked.add(title + ": " + message);
            return answers.isEmpty() ? options.length - 1 : answers.remove(0);
        };
    }

    @AfterEach
    void panes() {
        StaleEditNotice.asker = StaleEditNotice.PANES;
    }

    private Library now() {
        return ((LibraryState.Available) library.state()).library();
    }

    private static BookmarkCapture.Proposal proposal() {
        return BookmarkCapture.propose(new ChartViewState(new SkyPosition(23.462, 30.6602), 2.0, 8.0,
                null, null), List.of(), null, new Observer(59.913, 10.752, NIGHT));
    }

    private static BookmarkLibrary.Draft observation(String title, String note) {
        return new BookmarkLibrary.Draft(title, new SavedView(23.462, 30.6602, 2), List.of(),
                Optional.empty(), Optional.of(new ChartTime(NIGHT, ChartTime.Purpose.OBSERVATION)),
                Optional.of(new Place(59.913, 10.752)), Optional.of(note));
    }

    private AddBookmarkDialog.Content edit(String id) {
        AddBookmarkDialog.Content content = new AddBookmarkDialog.Content(EN, library,
                new AddBookmarkDialog.Editing((Node.Bookmark) now().find(id).orElseThrow(),
                        BookmarkLibrary.ROOT, proposal().view(), proposal()), Subject::id, Links.system());
        content.whenDone(() -> saves++);
        return content;
    }

    @Test
    void aBookmarkChangedBehindItsDialogIsNotOverwrittenAndTheDraftIsKept() throws Exception {
        String id = library.add(BookmarkLibrary.ROOT, 0, observation("M 33", "first light"));
        AddBookmarkDialog.Content dialog = edit(id);
        dialog.note.setText("my careful correction");
        // Meanwhile another program rewrites the entry.
        library.update(id, observation("M 33", "40 x 120 s, written by the import"), library.version(id));

        dialog.add(); // the reader answers: back to my draft
        assertEquals(0, saves, "the dialog stays open");
        assertEquals("my careful correction", dialog.note.getText(), "with the draft as typed");
        assertEquals(Optional.of("40 x 120 s, written by the import"),
                ((Node.Bookmark) now().find(id).orElseThrow()).note(), "and nothing was saved");
        assertTrue(asked.get(0).startsWith("Entry Changed: This entry was changed after you opened it"),
                asked.get(0));
        assertEquals(EN.say("bookmark.stale.kept"), dialog.status.getText());

        // Show current, then save mine anyway.
        asked.clear();
        answers.addAll(List.of(0, 0, 1));
        dialog.add();
        assertTrue(asked.get(1).contains("Note: 40 x 120 s, written by the import"), asked.get(1));
        assertTrue(asked.get(1).contains("Title: M 33") && asked.get(1).contains("In: Bookmarks"));
        assertEquals(1, saves);
        assertEquals(Optional.of("my careful correction"),
                ((Node.Bookmark) now().find(id).orElseThrow()).note(), "replaced on the reader's word");
    }

    @Test
    void savingMineAnywayReplacesWhatWasShownAndNothingNewer() throws Exception {
        String id = library.add(BookmarkLibrary.ROOT, 0, observation("M 33", "first"));
        AddBookmarkDialog.Content dialog = edit(id);
        library.update(id, observation("M 33", "second"), library.version(id));
        // While the reader is deciding, it changes once more.
        StaleEditNotice.asker = (parent, message, title, options) -> {
            asked.add(message);
            if (asked.size() == 1) {
                try {
                    library.update(id, observation("M 33", "third"), library.version(id));
                } catch (java.io.IOException impossible) {
                    throw new IllegalStateException(impossible);
                }
                return 1;
            }
            return 2;
        };
        dialog.add();
        assertEquals(2, asked.size(), "asked again: what they agreed to replace is not what is there");
        assertEquals(Optional.of("third"), ((Node.Bookmark) now().find(id).orElseThrow()).note());
    }

    @Test
    void aFolderAndAnObjectSayTheSame() throws Exception {
        String folder = library.addFolder(BookmarkLibrary.ROOT, 0, "Imaging");
        FolderDialog.Content folderDialog = new FolderDialog.Content(EN, library,
                (Node.Folder) now().find(folder).orElseThrow());
        folderDialog.done = () -> saves++;
        folderDialog.name.setText("Imaging, mine");
        library.rename(folder, "Imaging 2026", library.version(folder));
        folderDialog.save();
        assertEquals(0, saves);
        assertEquals("Imaging 2026", ((Node.Folder) now().find(folder).orElseThrow()).title());
        assertEquals("Imaging, mine", folderDialog.name.getText());
        answers.add(1);
        folderDialog.save();
        assertEquals("Imaging, mine", ((Node.Folder) now().find(folder).orElseThrow()).title());

        String night = library.add(BookmarkLibrary.ROOT, 0, observation("M 31", "wide"));
        String object = library.addObject(night, 0, new BookmarkLibrary.ObjectDraft("M 32",
                new SavedView(10.6743, 40.8653, 0.5), Optional.empty(), Optional.empty(), List.of()));
        ObservedObject held = now().object(object).orElseThrow().object();
        ObjectDialog.Content objectDialog = (ObjectDialog.Content) ObjectDialog.editorForStudy(EN, library,
                (Node.Bookmark) now().find(night).orElseThrow(), BookmarkLibrary.ROOT, held, proposal(),
                Subject::id);
        objectDialog.title.setText("M 32, mine");
        library.updateObject(object, new BookmarkLibrary.ObjectDraft("M 32", held.view(), Optional.empty(),
                Optional.of("written by the import"), List.of()), library.version(object));
        asked.clear();
        answers.add(0);
        objectDialog.save();
        assertTrue(asked.get(1).contains("In: M 31") && asked.get(1).contains("written by the import"),
                asked.get(1));
        assertEquals("M 32", now().object(object).orElseThrow().object().title(), "not saved");
        assertEquals("M 32, mine", objectDialog.title.getText());
    }

    @Test
    void theIntegrationIsOffUntilTheOwnerTurnsItOnHereAndIsTurnedOffHere(@TempDir Path folder)
            throws Exception {
        IntegrationStore store = IntegrationStore.inFolder(folder);
        IntegrationDialog.Content dialog = new IntegrationDialog.Content(EN, store);
        assertFalse(dialog.enabled.isSelected(), "off by default");
        assertTrue(dialog.task.isSelected(), "and reading is task-scoped by default");
        assertFalse(dialog.whole.isEnabled(), "the reading choice waits for the switch");

        dialog.enabled.setSelected(true);
        dialog.whole.setSelected(true);
        dialog.save();
        IntegrationState kept = IntegrationStore.inFolder(folder).read();
        assertTrue(kept.enabled());
        assertEquals(IntegrationState.Reading.LIBRARY, kept.reading());

        IntegrationDialog.Content again = new IntegrationDialog.Content(EN, store);
        assertTrue(again.enabled.isSelected() && again.whole.isSelected());
        again.enabled.setSelected(false);
        again.save();
        assertFalse(IntegrationStore.inFolder(folder).read().enabled(), "turned off where it was turned on");

        // A file that cannot be understood is shown as off, said, and written afresh by Save.
        java.nio.file.Files.writeString(folder.resolve("bookmarks-integration.json"), "{ \"enabled\": true }");
        IntegrationDialog.Content broken = new IntegrationDialog.Content(EN, store);
        assertFalse(broken.enabled.isSelected());
        assertTrue(broken.status.getText().contains("treated as off"), broken.status.getText());
        broken.save();
        assertFalse(IntegrationStore.inFolder(folder).read().enabled());
    }

    /** Found by running the candidate: the dialog was packed too short and hid its last two texts. */
    @Test
    void theIntegrationDialogIsTallEnoughToShowEveryWordInBothLanguages(@TempDir Path folder) {
        for (InterfaceText said : List.of(EN, InterfaceText.forLanguage("nb-NO"))) {
            IntegrationDialog.Content dialog = new IntegrationDialog.Content(said,
                    IntegrationStore.inFolder(folder));
            dialog.setSize(dialog.getPreferredSize());
            layOut(dialog);
            List<javax.swing.JTextArea> texts = new ArrayList<>();
            collect(dialog, texts);
            assertEquals(3, texts.size());
            for (javax.swing.JTextArea text : texts) {
                java.awt.Rectangle shown = javax.swing.SwingUtilities.convertRectangle(text.getParent(),
                        text.getBounds(), dialog);
                text.setSize(text.getWidth(), Short.MAX_VALUE);
                int needed = text.getUI().getPreferredSize(text).height;
                assertTrue(shown.height >= needed, said.language() + ": every line of \""
                        + text.getText().substring(0, 30) + "...\" is shown (" + shown.height + " of "
                        + needed + ")");
                assertTrue(shown.y + shown.height <= dialog.save.getParent().getParent().getY(),
                        said.language() + ": and none of it is under the buttons");
            }
        }
    }

    /** Found by running the candidate: the line under a stale edit was cut off with an ellipsis. */
    @Test
    void theLineAfterAStaleEditFitsInTheNarrowestDialogInBothLanguages() throws Exception {
        for (InterfaceText said : List.of(EN, InterfaceText.forLanguage("nb-NO"))) {
            String folder = library.addFolder(BookmarkLibrary.ROOT, 0, "Imaging");
            FolderDialog.Content dialog = new FolderDialog.Content(said, library,
                    (Node.Folder) now().find(folder).orElseThrow());
            // The dialog is sized when it opens, before there is any line to show.
            dialog.setSize(dialog.getPreferredSize());
            library.rename(folder, "Imaging 2026", library.version(folder));
            dialog.save(); // the reader answers: back to my draft
            assertEquals(said.say("bookmark.stale.kept"), dialog.status.getText());
            layOut(dialog);
            assertTrue(dialog.status.getPreferredSize().width <= dialog.status.getWidth(),
                    said.language() + ": \"" + dialog.status.getText() + "\" needs "
                            + dialog.status.getPreferredSize().width + " and has "
                            + dialog.status.getWidth());
        }
    }

    private static void layOut(java.awt.Container container) {
        container.doLayout();
        for (java.awt.Component child : container.getComponents()) {
            if (child instanceof java.awt.Container inner) {
                layOut(inner);
            }
        }
    }

    private static void collect(java.awt.Container container, List<javax.swing.JTextArea> into) {
        for (java.awt.Component child : container.getComponents()) {
            if (child instanceof javax.swing.JTextArea text) {
                into.add(text);
            } else if (child instanceof java.awt.Container inner) {
                collect(inner, into);
            }
        }
    }

    @Test
    void bothLanguagesHaveTheWords() {
        InterfaceText nb = InterfaceText.forLanguage("nb-NO");
        for (String key : List.of("bookmark.stale.question", "bookmark.stale.mine",
                "bookmark.integration.label", "bookmark.integration.older",
                "bookmark.integration.conversation")) {
            assertTrue(nb.sayIfDefined(key) != null && !nb.say(key).equals(EN.say(key)), key);
        }
    }
}
