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
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;

import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.ChartTime;
import juranometria.bookmark.LibraryState;
import juranometria.bookmark.Node;
import juranometria.bookmark.Subject;
import juranometria.ui.Explain;
import juranometria.ui.language.InterfaceText;
import juranometria.ui.language.MnemonicText;

/**
 * Add Bookmark… (#681 stage 2; rulings of 2026-11-02 on #497): saves the
 * current view, with the objects, time and place the reader chooses, into
 * the bookmark library. Modal, like Export: the title, the folder, the view
 * line (the view is always saved), the subjects in the reader's order with
 * Move up, Move down and Remove, the main object (or none), the explicit
 * Include chart time and Include place boxes with their values written out,
 * the chosen folder's fields if it has any (#753), the note, Cancel and Add.
 * Enter adds; Escape, Cancel and the close box add
 * nothing.
 */
public final class AddBookmarkDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    /** The Add button's name, for journeys. */
    public static final String ADD = "bookmarkAdd";


    private AddBookmarkDialog(Window owner, InterfaceText said, Content content) {
        super(owner, said.say("bookmark.add.title"), ModalityType.APPLICATION_MODAL);
        getAccessibleContext().setAccessibleName(said.say("bookmark.add.title"));
        getAccessibleContext().setAccessibleDescription(said.say("bookmark.add.explain"));
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        content.whenDone(this::dispose);
        setContentPane(content);
        getRootPane().registerKeyboardAction(event -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().setDefaultButton(content.add);
        pack();
        setLocationRelativeTo(owner);
        content.fields.whenResized(this::pack);
    }

    /** Opens the dialog over the chart window; adds only on the reader's Add. */
    public static void open(Window owner, InterfaceText said, BookmarkLibrary library,
                            BookmarkCapture.Proposal proposal, Function<Subject, String> nameOf,
                            String suggestedTitle) {
        new AddBookmarkDialog(owner, said,
                new Content(said, library, proposal, nameOf, suggestedTitle)).setVisible(true);
    }

    /** The dialog's content, constructible without a window for tests and photographs. */
    public static final class Content extends JPanel {

        private static final long serialVersionUID = 1L;

        private final InterfaceText said;
        private final BookmarkLibrary library;
        private final BookmarkCapture.Proposal proposal;
        final JTextField title;
        final JComboBox<FolderChoice> folder;
        final DefaultListModel<Subject> subjects = new DefaultListModel<>();
        final JList<Subject> list;
        final JComboBox<Object> primary;
        final JCheckBox time;
        final JTextField instant;
        final JCheckBox currentView;
        final JCheckBox currentSubjects;
        final JRadioButton event;
        final JRadioButton observation;
        final JCheckBox place;
        /** For an observation that holds objects: takes the chart's place now in place of the stored one. */
        final JCheckBox placeNow;
        final JTextArea note;
        final JButton add;
        final JLabel status;
        /** The chosen folder's fields and what the bookmark holds for them (#753). */
        final FieldsSection fields;
        private Runnable done = () -> { };
        private final Optional<Editing> editing;

        /** Add: the proposal from the chart as it stands. */
        public Content(InterfaceText said, BookmarkLibrary library, BookmarkCapture.Proposal proposal,
                       Function<Subject, String> nameOf, String suggestedTitle) {
            this(said, library, proposal, nameOf, suggestedTitle, Optional.empty(), Links.system());
        }

        /** Edit: a stored bookmark, its folder, and the chart's view and context now. */
        public Content(InterfaceText said, BookmarkLibrary library, Editing editing,
                       Function<Subject, String> nameOf) {
            this(said, library, editing, nameOf, Links.system());
        }

        /** Edit, with the way a link is opened stated. */
        Content(InterfaceText said, BookmarkLibrary library, Editing editing,
                Function<Subject, String> nameOf, Links links) {
            this(said, library, editing.proposal(), nameOf, editing.bookmark().title(),
                    Optional.of(editing), links);
        }

        private Content(InterfaceText said, BookmarkLibrary library, BookmarkCapture.Proposal proposal,
                        Function<Subject, String> nameOf, String suggestedTitle,
                        Optional<Editing> editing, Links links) {
            super(new BorderLayout(0, 10));
            this.said = said;
            this.library = library;
            this.proposal = proposal;
            this.editing = editing;
            MnemonicText letters = MnemonicText.in(said);
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            JPanel form = new JPanel(new GridBagLayout());
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = 0;
            c.insets = new Insets(3, 3, 3, 3);
            c.anchor = GridBagConstraints.WEST;
            c.fill = GridBagConstraints.HORIZONTAL;

            title = new JTextField(suggestedTitle, 28);
            labelled(form, c, "bookmark.add.name", title, letters);

            folder = new JComboBox<>(folders(library, said).toArray(new FolderChoice[0]));
            labelled(form, c, "bookmark.add.folder", folder, letters);

            c.gridx = 0;
            c.gridy++;
            c.gridwidth = 2;
            JLabel view = new JLabel(proposal.view().wholeSky()
                    ? said.say("bookmark.view.wholeSky")
                    : said.say("bookmark.add.view",
                            juranometria.chart.SkyFormat.formatRa(proposal.view().raDegrees()) + ", "
                                    + juranometria.chart.SkyFormat.formatDec(proposal.view().decDegrees()),
                            field(proposal.view().fieldWidthDegrees())));
            form.add(view, c);
            currentView = new JCheckBox(editing.map(e -> e.currentView().wholeSky()).orElse(false)
                    ? said.say("bookmark.view.wholeSky")
                    : said.say("bookmark.edit.view.label",
                            editing.map(e -> juranometria.chart.SkyFormat.formatRa(e.currentView().raDegrees()) + ", "
                                    + juranometria.chart.SkyFormat.formatDec(e.currentView().decDegrees())).orElse(""),
                            editing.map(e -> field(e.currentView().fieldWidthDegrees())).orElse("")));
            currentView.getAccessibleContext().setAccessibleName(said.say("bookmark.edit.view.a11y"));
            Explain.control(currentView, said.say("bookmark.edit.view.hover"),
                    said.say("bookmark.edit.view.explain"));
            if (editing.isPresent()) {
                c.gridy++;
                form.add(currentView, c);
            }
            currentSubjects = new JCheckBox(said.say("bookmark.edit.subjects.label",
                    editing.map(e -> e.now().subjects().size()).orElse(0)));
            currentSubjects.getAccessibleContext().setAccessibleName(said.say("bookmark.edit.subjects.a11y"));
            Explain.control(currentSubjects, said.say("bookmark.edit.subjects.hover"),
                    said.say("bookmark.edit.subjects.explain"));
            if (editing.isPresent()) {
                c.gridy++;
                form.add(currentSubjects, c);
            }

            for (Subject s : proposal.subjects()) {
                subjects.addElement(s);
            }
            list = new JList<>(subjects);
            list.setVisibleRowCount(Math.max(3, Math.min(6, subjects.size())));
            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            list.setCellRenderer(new DefaultListCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                              boolean selected, boolean focused) {
                    return super.getListCellRendererComponent(l, nameOf.apply((Subject) value),
                            index, selected, focused);
                }
            });
            list.getAccessibleContext().setAccessibleName(said.say("bookmark.add.subjects.a11y"));
            Explain.control(list, said.say("bookmark.add.subjects.hover"),
                    said.say("bookmark.add.subjects.explain"));
            c.gridy++;
            JLabel subjectsLabel = new JLabel(said.say(subjects.isEmpty()
                    ? "bookmark.add.subjects.none" : "bookmark.add.subjects.label"));
            subjectsLabel.setLabelFor(list);
            form.add(subjectsLabel, c);
            if (!subjects.isEmpty() || editing.isPresent()) {
                c.gridy++;
                JPanel row = new JPanel(new BorderLayout(6, 0));
                row.add(new JScrollPane(list), BorderLayout.CENTER);
                JPanel moves = new JPanel();
                moves.setLayout(new BoxLayout(moves, BoxLayout.Y_AXIS));
                moves.add(button("bookmark.add.up", () -> shift(-1)));
                moves.add(button("bookmark.add.down", () -> shift(1)));
                moves.add(button("bookmark.add.remove", this::removeSelected));
                row.add(moves, BorderLayout.EAST);
                form.add(row, c);
                if (!subjects.isEmpty()) {
                    list.setSelectedIndex(0);
                }
            }

            primary = new JComboBox<>();
            primary.setRenderer(new DefaultListCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                              boolean selected, boolean focused) {
                    String shown = value instanceof Subject s ? nameOf.apply(s)
                            : said.say("bookmark.add.primary.none");
                    return super.getListCellRendererComponent(l, shown, index, selected, focused);
                }
            });
            refreshPrimary(proposal.primary());
            if (!subjects.isEmpty() || editing.isPresent()) {
                c.gridwidth = 1;
                labelled(form, c, "bookmark.add.primary", primary, letters);
            }
            currentSubjects.addItemListener(e -> {
                BookmarkCapture.Proposal from = currentSubjects.isSelected() && editing.isPresent()
                        ? editing.get().now() : proposal;
                subjects.clear();
                for (Subject s : from.subjects()) {
                    subjects.addElement(s);
                }
                refreshPrimary(from.primary());
                if (!subjects.isEmpty()) {
                    list.setSelectedIndex(0);
                }
            });

            c.gridx = 0;
            c.gridy++;
            c.gridwidth = 2;
            form.add(new JSeparator(), c);

            time = new JCheckBox(said.say("bookmark.add.time.label"), proposal.timeTicked());
            letters.apply(time, "bookmark.add.time.mnemonic");
            time.getAccessibleContext().setAccessibleName(said.say("bookmark.add.time.a11y"));
            Explain.control(time, said.say("bookmark.add.time.hover"), said.say("bookmark.add.time.explain"));
            instant = new JTextField(TYPED.format(proposal.instant()), 17);
            instant.getAccessibleContext().setAccessibleName(said.say("bookmark.add.instant.a11y"));
            Explain.control(instant, said.say("bookmark.add.instant.hover"),
                    said.say("bookmark.add.instant.explain"));
            JPanel timeRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
            timeRow.add(time);
            timeRow.add(instant);
            timeRow.add(new JLabel("UTC"));
            c.gridy++;
            form.add(timeRow, c);
            event = new JRadioButton(said.say("bookmark.add.time.event"), true);
            observation = new JRadioButton(said.say("bookmark.add.time.observation"));
            ButtonGroup purpose = new ButtonGroup();
            purpose.add(event);
            purpose.add(observation);
            Explain.control(event, said.say("bookmark.add.time.event.hover"),
                    said.say("bookmark.add.time.event.explain"));
            Explain.control(observation, said.say("bookmark.add.time.observation.hover"),
                    said.say("bookmark.add.time.observation.explain"));
            JPanel purposes = new JPanel(new FlowLayout(FlowLayout.LEADING, 18, 0));
            purposes.add(event);
            purposes.add(observation);
            c.gridy++;
            form.add(purposes, c);
            if (proposal.hasBody()) {
                JLabel why = new JLabel(said.say("bookmark.add.time.why"));
                why.setFont(why.getFont().deriveFont(why.getFont().getSize2D() - 1f));
                c.gridy++;
                form.add(why, c);
            }
            time.addItemListener(e -> purposeFollows());
            purposeFollows();

            String lat = degrees(proposal.place().latitudeDegrees());
            String lon = degrees(proposal.place().eastLongitudeDegrees());
            place = new JCheckBox(said.say("bookmark.add.place.label", lat, lon), false);
            letters.apply(place, "bookmark.add.place.mnemonic");
            place.getAccessibleContext().setAccessibleName(said.say("bookmark.add.place.a11y", lat, lon));
            if (proposal.wholeSky()) {
                // A whole-sky bookmark keeps both (#687, R-11): the boxes
                // are ticked and held, and the reason is said.
                time.setSelected(true);
                time.setEnabled(false);
                place.setSelected(true);
                place.setEnabled(false);
                purposeFollows();
                Explain.control(place, said.say("bookmark.add.wholeSky.required"),
                        said.say("bookmark.add.wholeSky.required"));
                Explain.control(time, said.say("bookmark.add.wholeSky.required"),
                        said.say("bookmark.add.wholeSky.required"));
            }
            Explain.control(place, said.say("bookmark.add.place.hover"), said.say("bookmark.add.place.explain"));
            c.gridy++;
            form.add(place, c);
            String latNow = degrees(editing.map(e -> e.now().place().latitudeDegrees()).orElse(0.0));
            String lonNow = degrees(editing.map(e -> e.now().place().eastLongitudeDegrees()).orElse(0.0));
            placeNow = new JCheckBox(said.say("bookmark.edit.placeNow.label", latNow, lonNow));
            placeNow.getAccessibleContext().setAccessibleName(said.say("bookmark.edit.placeNow.a11y"));
            Explain.control(placeNow, said.say("bookmark.edit.placeNow.hover"),
                    said.say("bookmark.edit.placeNow.explain"));
            if (editing.filter(e -> !e.bookmark().objects().isEmpty()).isPresent()) {
                c.gridy++;
                form.add(placeNow, c);
            }

            fields = new FieldsSection(said, links, this::say,
                    editing.map(e -> e.bookmark().values()).orElse(List.of()));
            c.gridy++;
            form.add(fields, c);

            note = new JTextArea(3, 30);
            note.setLineWrap(true);
            note.setWrapStyleWord(true);
            note.getAccessibleContext().setAccessibleName(said.say("bookmark.add.note.a11y"));
            Explain.control(note, said.say("bookmark.add.note.hover"), said.say("bookmark.add.note.explain"));
            c.gridy++;
            JLabel noteLabel = new JLabel(said.say("bookmark.add.note.label"));
            noteLabel.setLabelFor(note);
            letters.apply(noteLabel, "bookmark.add.note.mnemonic");
            form.add(noteLabel, c);
            c.gridy++;
            form.add(new JScrollPane(note), c);

            add(form, BorderLayout.CENTER);

            status = new JLabel(" ");
            add = new JButton(said.say(editing.isPresent() ? "bookmark.edit.ok.label" : "bookmark.add.ok.label"));
            add.setName(ADD);
            add.getAccessibleContext().setAccessibleName(said.say("bookmark.add.ok.a11y"));
            Explain.control(add, said.say("bookmark.add.ok.hover"), said.say("bookmark.add.ok.explain"));
            add.addActionListener(e -> add());
            JButton cancel = new JButton(said.say("bookmark.add.cancel.label"));
            cancel.getAccessibleContext().setAccessibleName(said.say("bookmark.add.cancel.a11y"));
            Explain.selfExplanatory(cancel, said.say("bookmark.add.cancel.explain"));
            cancel.addActionListener(e -> done.run());
            JPanel foot = new JPanel(new BorderLayout(8, 0));
            foot.add(status, BorderLayout.CENTER);
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
            buttons.add(cancel);
            buttons.add(add);
            foot.add(buttons, BorderLayout.EAST);
            add(foot, BorderLayout.SOUTH);
            editing.ifPresent(e -> {
                Node.Bookmark b = e.bookmark();
                b.time().ifPresent(t -> {
                    observation.setSelected(t.purpose() == ChartTime.Purpose.OBSERVATION);
                    event.setSelected(t.purpose() == ChartTime.Purpose.EVENT);
                });
                place.setSelected(b.place().isPresent());
                note.setText(b.note().orElse(""));
                for (int i = 0; i < folder.getItemCount(); i++) {
                    if (folder.getItemAt(i).id().equals(e.parentId())) {
                        folder.setSelectedIndex(i);
                    }
                }
            });
            fieldsFollow();
            folder.addActionListener(e -> fieldsFollow());
            purposeFollows();
            if (editing.filter(e -> !e.bookmark().objects().isEmpty()).isPresent()) {
                // An observation that holds objects keeps its observation
                // time and its place (#765, S-1): the objects are read at
                // them. The instant itself can still be corrected.
                for (JComponent kept : List.of(time, place, event, observation)) {
                    kept.setEnabled(false);
                    Explain.control(kept, said.say("bookmark.edit.holdsObjects.hover"),
                            said.say("bookmark.edit.holdsObjects.explain"));
                }
            }
            refuseIfUnavailable();
        }

        void whenDone(Runnable done) {
            this.done = done;
        }

        private void labelled(JPanel form, GridBagConstraints c, String stem, JComponent field,
                              MnemonicText letters) {
            c.gridy++;
            c.gridx = 0;
            c.gridwidth = 1;
            JLabel label = new JLabel(said.say(stem + ".label"));
            label.setLabelFor(field);
            letters.apply(label, stem + ".mnemonic");
            form.add(label, c);
            c.gridx = 1;
            field.getAccessibleContext().setAccessibleName(said.say(stem + ".a11y"));
            Explain.control(field, said.say(stem + ".hover"), said.say(stem + ".explain"));
            form.add(field, c);
            c.gridx = 0;
        }

        private JButton button(String stem, Runnable action) {
            JButton b = new JButton(said.say(stem + ".label"));
            b.getAccessibleContext().setAccessibleName(said.say(stem + ".a11y"));
            Explain.control(b, said.say(stem + ".hover"), said.say(stem + ".explain"));
            b.addActionListener(e -> action.run());
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            return b;
        }

        /** Moves the chosen subject; package-visible for tests. */
        void shift(int by) {
            int at = list.getSelectedIndex();
            int to = at + by;
            if (at < 0 || to < 0 || to >= subjects.size()) {
                return;
            }
            Subject moved = subjects.remove(at);
            subjects.add(to, moved);
            list.setSelectedIndex(to);
        }

        private void removeSelected() {
            int at = list.getSelectedIndex();
            if (at < 0) {
                return;
            }
            Object chosen = primary.getSelectedItem();
            subjects.remove(at);
            refreshPrimary(chosen instanceof Subject s ? Optional.of(s) : Optional.empty());
            if (!subjects.isEmpty()) {
                list.setSelectedIndex(Math.min(at, subjects.size() - 1));
            }
        }

        private void refreshPrimary(Optional<Subject> chosen) {
            primary.removeAllItems();
            primary.addItem(Optional.empty());
            for (int i = 0; i < subjects.size(); i++) {
                primary.addItem(subjects.get(i));
            }
            primary.setSelectedIndex(0);
            if (chosen.isPresent()) {
                for (int i = 0; i < subjects.size(); i++) {
                    if (subjects.get(i).equals(chosen.get())) {
                        primary.setSelectedIndex(i + 1);
                    }
                }
            }
        }

        /** The fields are the chosen folder's; what was typed is never lost by choosing. */
        private void fieldsFollow() {
            if (library.state() instanceof LibraryState.Available a
                    && folder.getSelectedItem() instanceof FolderChoice chosen) {
                fields.show(a.library(), chosen.id());
            }
        }

        private void purposeFollows() {
            event.setEnabled(time.isSelected());
            observation.setEnabled(time.isSelected());
            instant.setEnabled(time.isSelected());
        }

        private void refuseIfUnavailable() {
            String reason = switch (library.state()) {
                case LibraryState.Available a -> null;
                case LibraryState.Newer n -> said.say("bookmark.refused.newer");
                case LibraryState.Unreadable u -> said.say("bookmark.refused.unreadable");
            };
            if (reason != null) {
                add.setEnabled(false);
                say(reason);
            }
        }

        private void say(String sentence) {
            status.setText(sentence);
            status.getAccessibleContext().setAccessibleName(sentence);
        }

        /** The draft the dialog would save now, or empty with a reason said; package-visible for tests. */
        Optional<BookmarkLibrary.Draft> draftOrRefuse() {
            java.time.Instant typed = proposal.instant();
            if (time.isSelected()) {
                typed = parseInstant(instant.getText().strip());
                if (typed == null) {
                    say(said.say("bookmark.refused.time"));
                    return Optional.empty();
                }
            }
            juranometria.bookmark.SavedView view = editing.isPresent() && currentView.isSelected()
                    ? editing.get().currentView() : proposal.view();
            BookmarkCapture.Proposal at = new BookmarkCapture.Proposal(view, proposal.subjects(),
                    proposal.primary(), typed, proposal.timeTicked(),
                    editing.isPresent() && placeNow.isSelected() ? editing.get().now().place() : proposal.place());
            return Optional.of(draftFrom(at));
        }

        /** The draft the dialog would add now; package-visible for tests. */
        BookmarkLibrary.Draft draft() {
            return draftOrRefuse().orElseThrow();
        }

        private BookmarkLibrary.Draft draftFrom(BookmarkCapture.Proposal at) {
            List<Subject> ordered = new ArrayList<>();
            for (int i = 0; i < subjects.size(); i++) {
                ordered.add(subjects.get(i));
            }
            Object chosen = primary.getSelectedItem();
            return BookmarkCapture.draft(at, title.getText(), ordered,
                    chosen instanceof Subject s ? Optional.of(s) : Optional.empty(),
                    time.isSelected(),
                    observation.isSelected() ? ChartTime.Purpose.OBSERVATION : ChartTime.Purpose.EVENT,
                    place.isSelected(), note.getText(), fields.values());
        }

        /** Adds the bookmark, or says why not; package-visible for tests. */
        void add() {
            if (title.getText().isBlank()) {
                say(said.say("bookmark.refused.title"));
                title.requestFocusInWindow();
                return;
            }
            FolderChoice into = (FolderChoice) folder.getSelectedItem();
            Optional<BookmarkLibrary.Draft> draft = draftOrRefuse();
            if (draft.isEmpty()) {
                return;
            }
            try {
                if (editing.isPresent()) {
                    // One change: the content and the folder kept together, or neither.
                    String id = editing.get().bookmark().id();
                    String expected = juranometria.bookmark.BookmarkDocument.version(
                            editing.get().bookmark());
                    while (true) {
                        try {
                            library.updateAndMove(id, draft.get(), into.id(), expected);
                            break;
                        } catch (BookmarkLibrary.StaleEdit stale) {
                            // Changed since this dialog opened: nothing was saved, the draft stays.
                            if (StaleEditNotice.ask(this, said, library, id)
                                    != StaleEditNotice.Choice.SAVE_MINE) {
                                say(said.say("bookmark.stale.kept"));
                                return;
                            }
                            expected = stale.current();
                        }
                    }
                } else {
                    library.add(into.id(), Integer.MAX_VALUE, draft.get());
                }
                done.run();
            } catch (IOException | IllegalStateException | IllegalArgumentException refused) {
                say(said.say("bookmark.refused.notsaved", refused.getMessage()));
            }
        }
    }

    /**
     * A stored bookmark being edited: where it stands, and the chart's view
     * and context now - for *Use the current view* and for the time and
     * place a bookmark without them would offer.
     */
    public record Editing(Node.Bookmark bookmark, String parentId,
                          juranometria.bookmark.SavedView currentView, BookmarkCapture.Proposal now) {

        BookmarkCapture.Proposal proposal() {
            Node.Bookmark b = bookmark;
            return new BookmarkCapture.Proposal(b.view(), b.subjects(), b.primary(),
                    b.time().map(juranometria.bookmark.ChartTime::instant).orElse(now.instant()),
                    b.time().isPresent(), b.place().orElse(now.place()));
        }
    }

    /** Opens the dialog editing a stored bookmark. */
    public static void edit(Window owner, InterfaceText said, BookmarkLibrary library, Editing editing,
                            Function<Subject, String> nameOf) {
        AddBookmarkDialog dialog = new AddBookmarkDialog(owner, said,
                new Content(said, library, editing, nameOf));
        dialog.setTitle(said.say("bookmark.edit.title"));
        dialog.getAccessibleContext().setAccessibleName(said.say("bookmark.edit.title"));
        dialog.setVisible(true);
    }

    /** The typed shape of a chart time: Place and Time's own, in UTC. */
    static final DateTimeFormatter TYPED = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss", Locale.ROOT)
            .withResolverStyle(java.time.format.ResolverStyle.STRICT).withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter TYPED_SHORT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm", Locale.ROOT)
            .withResolverStyle(java.time.format.ResolverStyle.STRICT).withZone(ZoneOffset.UTC);

    /** The stated shape, with or without seconds, in UTC; null otherwise. */
    static java.time.Instant parseInstant(String text) {
        for (DateTimeFormatter format : new DateTimeFormatter[] {TYPED, TYPED_SHORT}) {
            try {
                return java.time.Instant.from(format.parse(text));
            } catch (java.time.format.DateTimeParseException other) {
                // the other shape may fit
            }
        }
        return null;
    }

    /** A folder the bookmark can go into, shown with its path. */
    record FolderChoice(String id, String shown) {
        @Override
        public String toString() {
            return shown;
        }
    }

    static List<FolderChoice> folders(BookmarkLibrary library, InterfaceText said) {
        List<FolderChoice> out = new ArrayList<>();
        String root = said.say("bookmark.root");
        out.add(new FolderChoice(BookmarkLibrary.ROOT, root));
        if (library.state() instanceof LibraryState.Available a) {
            walk(a.library().root(), root, out);
        }
        return out;
    }

    private static void walk(List<Node> nodes, String path, List<FolderChoice> out) {
        for (Node n : nodes) {
            if (n instanceof Node.Folder f) {
                String shown = path + " ▸ " + f.title();
                out.add(new FolderChoice(f.id(), shown));
                walk(f.children(), shown, out);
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
