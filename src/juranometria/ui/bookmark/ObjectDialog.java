package juranometria.ui.bookmark;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.Library;
import juranometria.bookmark.LibraryState;
import juranometria.bookmark.Node;
import juranometria.bookmark.ObservedObject;
import juranometria.bookmark.SavedView;
import juranometria.bookmark.Subject;
import juranometria.ui.Explain;
import juranometria.ui.language.InterfaceText;

/**
 * Add Object… and the editing of an object (#766, ruled on #765): one
 * thing bookmarked inside an observation. The observation, its time and its
 * place are shown and cannot be changed here - an object has none of its
 * own. The reader gives the object a title, chooses which of the chart's
 * selected objects it is, or none, so that something the atlas does not
 * hold is marked by its view alone (S-2), and may write a note and fill the
 * folder's fields. The view is the chart's when the object is added (S-3).
 * A field left empty stores nothing and shows the observation's text (S-4).
 * Modal; Enter adds; Escape, Cancel and the close box change nothing.
 */
public final class ObjectDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss 'UTC'", Locale.ROOT).withZone(ZoneOffset.UTC);

    private ObjectDialog(Window owner, String title, InterfaceText said, Content content) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        getAccessibleContext().setAccessibleName(title);
        getAccessibleContext().setAccessibleDescription(said.say("bookmark.object.explain"));
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        content.done = this::dispose;
        setContentPane(content);
        getRootPane().registerKeyboardAction(event -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().setDefaultButton(content.save);
        pack();
        setLocationRelativeTo(owner);
        content.fields.whenResized(this::pack);
    }

    /** Opens the dialog to add an object to an observation; returns the new object's id, if one was added. */
    static Optional<String> add(Window owner, InterfaceText said, BookmarkLibrary library,
                                Node.Bookmark observation, String folderId, BookmarkCapture.Proposal now,
                                Function<Subject, String> nameOf) {
        Content content = new Content(said, library, observation, folderId, Optional.empty(), now, nameOf,
                Links.system());
        new ObjectDialog(owner, said.say("bookmark.object.add.title"), said, content).setVisible(true);
        return Optional.ofNullable(content.savedId);
    }

    /** Opens the dialog to change an object. */
    static void edit(Window owner, InterfaceText said, BookmarkLibrary library, Library.Held held,
                     String folderId, BookmarkCapture.Proposal now, Function<Subject, String> nameOf) {
        Content content = new Content(said, library, held.observation(), folderId, Optional.of(held.object()),
                now, nameOf, Links.system());
        new ObjectDialog(owner, said.say("bookmark.object.edit.title"), said, content).setVisible(true);
    }

    /** The content for adding, for photographs and studies. */
    public static JComponent contentForStudy(InterfaceText said, BookmarkLibrary library,
                                             Node.Bookmark observation, String folderId,
                                             BookmarkCapture.Proposal now, Function<Subject, String> nameOf) {
        return new Content(said, library, observation, folderId, Optional.empty(), now, nameOf, Links.system());
    }

    /** The content for editing an object, for photographs and studies. */
    public static JComponent editorForStudy(InterfaceText said, BookmarkLibrary library,
                                            Node.Bookmark observation, String folderId, ObservedObject object,
                                            BookmarkCapture.Proposal now, Function<Subject, String> nameOf) {
        return new Content(said, library, observation, folderId, Optional.of(object), now, nameOf, Links.system());
    }

    /** The dialog's content, constructible without a window for tests and photographs. */
    static final class Content extends JPanel {

        private static final long serialVersionUID = 1L;

        private final InterfaceText said;
        private final BookmarkLibrary library;
        private final Node.Bookmark observation;
        private final Optional<ObservedObject> editing;
        private final BookmarkCapture.Proposal now;
        private final Function<Subject, String> nameOf;
        final JTextField title;
        /** The chart's selected objects, the object's own target if it has one, and none. */
        final JComboBox<Object> target;
        final JCheckBox currentView;
        final JTextArea note;
        final FieldsSection fields;
        final JButton save;
        final JLabel status;
        Runnable done = () -> { };
        /** The id of the object this dialog added; null until it has. */
        String savedId;
        /** The title the dialog proposed last, so a title the reader typed is never replaced. */
        private String proposed;

        Content(InterfaceText said, BookmarkLibrary library, Node.Bookmark observation, String folderId,
                Optional<ObservedObject> editing, BookmarkCapture.Proposal now,
                Function<Subject, String> nameOf, Links links) {
            super(new BorderLayout(0, 10));
            this.said = said;
            this.library = library;
            this.observation = observation;
            this.editing = editing;
            this.now = now;
            this.nameOf = nameOf;
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            JPanel form = new JPanel(new GridBagLayout());
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = -1;
            c.insets = new Insets(3, 3, 3, 3);
            c.anchor = GridBagConstraints.WEST;
            c.fill = GridBagConstraints.HORIZONTAL;

            stated(form, c, "bookmark.object.in.label", observation.title());
            stated(form, c, "bookmark.object.when.label", said.say("bookmark.object.when",
                    WHEN.format(observation.time().orElseThrow().instant()),
                    degrees(observation.place().orElseThrow().latitudeDegrees()),
                    degrees(observation.place().orElseThrow().eastLongitudeDegrees())));

            List<Object> choices = new ArrayList<>();
            editing.flatMap(ObservedObject::target).ifPresent(choices::add);
            for (Subject s : now.subjects()) {
                if (!choices.contains(s)) {
                    choices.add(s);
                }
            }
            choices.add(Optional.empty());
            target = new JComboBox<>(choices.toArray());
            target.setRenderer(new DefaultListCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                              boolean selected, boolean focused) {
                    String shown = value instanceof Subject s ? nameOf.apply(s)
                            : said.say("bookmark.object.target.none");
                    return super.getListCellRendererComponent(l, shown, index, selected, focused);
                }
            });
            Object first = editing.isPresent()
                    ? editing.get().target().<Object>map(t -> t).orElse(Optional.empty())
                    : now.primary().<Object>map(p -> p).orElse(choices.get(0));
            target.setSelectedItem(first);
            labelled(form, c, "bookmark.object.target", target);

            SavedView kept = editing.map(ObservedObject::view).orElse(now.view());
            stated(form, c, "bookmark.object.view.label", editing.isPresent()
                    ? view(kept) : said.say("bookmark.object.view.now", view(kept)));
            currentView = new JCheckBox(now.view().wholeSky() ? said.say("bookmark.view.wholeSky")
                    : said.say("bookmark.edit.view.label",
                            juranometria.chart.SkyFormat.formatRa(now.view().raDegrees()) + ", "
                                    + juranometria.chart.SkyFormat.formatDec(now.view().decDegrees()),
                            field(now.view().fieldWidthDegrees())));
            currentView.getAccessibleContext().setAccessibleName(said.say("bookmark.edit.view.a11y"));
            Explain.control(currentView, said.say("bookmark.edit.view.hover"),
                    said.say("bookmark.object.view.explain"));
            if (editing.isPresent()) {
                c.gridy++;
                c.gridx = 1;
                form.add(currentView, c);
            }

            proposed = editing.map(ObservedObject::title).orElse(nameOfChosen());
            title = new JTextField(proposed, 28);
            labelled(form, c, "bookmark.object.title", title);
            target.addActionListener(e -> {
                if (editing.isEmpty() && title.getText().equals(proposed)) {
                    proposed = nameOfChosen();
                    title.setText(proposed);
                }
            });

            note = new JTextArea(editing.flatMap(ObservedObject::note).orElse(""), 3, 30);
            note.setLineWrap(true);
            note.setWrapStyleWord(true);
            labelled(form, c, "bookmark.object.note", new JScrollPane(note));
            note.getAccessibleContext().setAccessibleName(said.say("bookmark.object.note.a11y"));
            Explain.control(note, said.say("bookmark.object.note.hover"), said.say("bookmark.object.note.explain"));

            Map<String, String> through = new LinkedHashMap<>();
            observation.values().forEach(v -> through.put(v.fieldId(), v.value()));
            status = new JLabel(" ");
            fields = new FieldsSection(said, links, this::say,
                    editing.map(ObservedObject::values).orElse(List.of()), through);
            JLabel heading = new JLabel(said.say("bookmark.object.fields"));
            c.gridy++;
            c.gridx = 0;
            c.gridwidth = 2;
            c.insets = new Insets(10, 3, 0, 3);
            form.add(heading, c);
            c.gridy++;
            c.insets = new Insets(3, 3, 3, 3);
            form.add(fields, c);
            Optional<Library> stored = library.state() instanceof LibraryState.Available a
                    ? Optional.of(a.library()) : Optional.empty();
            stored.ifPresent(l -> fields.show(l, folderId));
            heading.setVisible(fields.isVisible());
            if (editing.isEmpty() && stored.filter(l -> l.format() < Library.WITH_OBJECTS).isPresent()) {
                // The first object makes the library format 3 (S-9): said before it is saved.
                c.gridy++;
                form.add(new JLabel("<html><body style='width: 330px'>"
                        + said.say("bookmark.object.upgrade") + "</body></html>"), c);
            }
            add(form, BorderLayout.CENTER);

            save = new JButton(said.say(editing.isPresent() ? "bookmark.edit.ok.label" : "bookmark.add.ok.label"));
            save.getAccessibleContext().setAccessibleName(said.say("bookmark.object.ok.a11y"));
            Explain.control(save, said.say("bookmark.object.ok.hover"), said.say("bookmark.object.ok.explain"));
            save.addActionListener(e -> save());
            JButton cancel = new JButton(said.say("bookmark.add.cancel.label"));
            cancel.getAccessibleContext().setAccessibleName(said.say("bookmark.add.cancel.a11y"));
            Explain.selfExplanatory(cancel, said.say("bookmark.object.cancel.explain"));
            cancel.addActionListener(e -> done.run());
            JPanel foot = new JPanel(new BorderLayout(8, 0));
            foot.add(status, BorderLayout.CENTER);
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
            buttons.add(cancel);
            buttons.add(save);
            foot.add(buttons, BorderLayout.EAST);
            add(foot, BorderLayout.SOUTH);

            String reason = switch (library.state()) {
                case LibraryState.Available a -> null;
                case LibraryState.Newer n -> said.say("bookmark.refused.newer");
                case LibraryState.Unreadable u -> said.say("bookmark.refused.unreadable");
            };
            if (reason != null) {
                save.setEnabled(false);
                say(reason);
            }
        }

        private String nameOfChosen() {
            return target.getSelectedItem() instanceof Subject s ? nameOf.apply(s) : "";
        }

        private String view(SavedView v) {
            return v.wholeSky() ? said.say("bookmark.view.wholeSky")
                    : said.say("bookmark.object.view",
                            juranometria.chart.SkyFormat.formatRa(v.raDegrees()) + ", "
                                    + juranometria.chart.SkyFormat.formatDec(v.decDegrees()),
                            field(v.fieldWidthDegrees()));
        }

        /** A line that states something of the observation; nothing in it can be changed. */
        private void stated(JPanel form, GridBagConstraints c, String key, String value) {
            c.gridy++;
            c.gridx = 0;
            c.gridwidth = 1;
            c.insets = new Insets(3, 3, 3, 12);
            form.add(new JLabel(said.say(key)), c);
            c.insets = new Insets(3, 3, 3, 3);
            c.gridx = 1;
            JLabel words = new JLabel(value);
            words.getAccessibleContext().setAccessibleName(said.say(key) + " " + value);
            form.add(words, c);
        }

        private void labelled(JPanel form, GridBagConstraints c, String stem, JComponent field) {
            c.gridy++;
            c.gridx = 0;
            c.gridwidth = 1;
            JLabel label = new JLabel(said.say(stem + ".label"));
            label.setLabelFor(field);
            c.insets = new Insets(3, 3, 3, 12);
            form.add(label, c);
            c.insets = new Insets(3, 3, 3, 3);
            c.gridx = 1;
            if (!(field instanceof JScrollPane)) {
                field.getAccessibleContext().setAccessibleName(said.say(stem + ".a11y"));
                Explain.control(field, said.say(stem + ".hover"), said.say(stem + ".explain"));
            }
            form.add(field, c);
        }

        private void say(String sentence) {
            status.setText(sentence);
            status.getAccessibleContext().setAccessibleName(sentence);
        }

        /** The draft the dialog would save now; package-visible for tests. */
        BookmarkLibrary.ObjectDraft draft() {
            SavedView view = editing.isPresent() && !currentView.isSelected() ? editing.get().view() : now.view();
            String words = note.getText();
            return new BookmarkLibrary.ObjectDraft(title.getText().strip(), view,
                    target.getSelectedItem() instanceof Subject s ? Optional.of(s) : Optional.empty(),
                    words.isBlank() ? Optional.empty() : Optional.of(words), fields.values());
        }

        /** Saves the object, or says why not; package-visible for tests. */
        void save() {
            if (title.getText().isBlank()) {
                say(said.say("bookmark.object.refused.title"));
                title.requestFocusInWindow();
                return;
            }
            try {
                if (editing.isPresent()) {
                    String expected = juranometria.bookmark.BookmarkDocument.version(editing.get());
                    while (true) {
                        try {
                            library.updateObject(editing.get().id(), draft(), expected);
                            break;
                        } catch (BookmarkLibrary.StaleEdit stale) {
                            // Changed since this dialog opened: nothing was saved, the draft stays.
                            if (StaleEditNotice.ask(this, said, library, editing.get().id())
                                    != StaleEditNotice.Choice.SAVE_MINE) {
                                say(said.say("bookmark.stale.kept"));
                                return;
                            }
                            expected = stale.current();
                        }
                    }
                } else {
                    savedId = library.addObject(observation.id(), Integer.MAX_VALUE, draft());
                }
                done.run();
            } catch (IOException | IllegalStateException | IllegalArgumentException refused) {
                say(said.say("bookmark.object.refused.notsaved", refused.getMessage()));
            }
        }
    }

    private static String field(double degrees) {
        return (degrees == Math.rint(degrees) ? Long.toString((long) degrees) : Double.toString(degrees)) + "°";
    }

    private static String degrees(double value) {
        return String.format(Locale.ROOT, "%.3f°", value);
    }
}
