package juranometria.ui.bookmark;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.FieldDefinition;
import juranometria.bookmark.Library;
import juranometria.bookmark.LibraryState;
import juranometria.bookmark.Node;
import juranometria.ui.Explain;
import juranometria.ui.language.InterfaceText;

/**
 * Edit Folder (#753): a folder's name, the folder it is in, and the fields
 * it defines for the bookmarks inside it, saved as one change. Removing a
 * field asks nothing, because no bookmark loses its text; while any still
 * keeps some, the field is listed below with *Bring Back*.
 */
final class FolderDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private FolderDialog(Window owner, InterfaceText said, Content content) {
        super(owner, said.say("bookmark.folder.edit.title"), ModalityType.APPLICATION_MODAL);
        getAccessibleContext().setAccessibleName(said.say("bookmark.folder.edit.title"));
        getAccessibleContext().setAccessibleDescription(said.say("bookmark.folder.edit.explain"));
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        content.done = this::dispose;
        setContentPane(content);
        getRootPane().registerKeyboardAction(event -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().setDefaultButton(content.save);
        pack();
        setLocationRelativeTo(owner);
        content.resized = this::pack;
    }

    static void open(Window owner, InterfaceText said, BookmarkLibrary library, Node.Folder folder) {
        new FolderDialog(owner, said, new Content(said, library, folder)).setVisible(true);
    }

    /** One field being edited; no id until it is saved. */
    private static final class Row {
        final Optional<String> id;
        final JTextField name;
        final JComboBox<String> type;

        Row(Optional<String> id, JTextField name, JComboBox<String> type) {
            this.id = id;
            this.name = name;
            this.type = type;
        }
    }

    /** The dialog's content, constructible without a window for tests and photographs. */
    static final class Content extends JPanel {

        private static final long serialVersionUID = 1L;
        private static final int MOST = 220;

        private final InterfaceText said;
        private final BookmarkLibrary library;
        private final Library stored;
        private final Node.Folder folder;
        final JTextField name;
        final JComboBox<AddBookmarkDialog.FolderChoice> in;
        private final List<Row> rows = new ArrayList<>();
        private final List<FolderFields.Removed> removed = new ArrayList<>();
        final JPanel fields = new JPanel(new GridBagLayout());
        final JPanel below = new JPanel(new GridBagLayout());
        final JLabel status = new JLabel(" ");
        final JButton addField;
        final JButton save;
        Runnable done = () -> { };
        Runnable resized = () -> { };

        Content(InterfaceText said, BookmarkLibrary library, Node.Folder folder) {
            super(new BorderLayout(0, 10));
            this.said = said;
            this.library = library;
            this.folder = folder;
            this.stored = library.state() instanceof LibraryState.Available a ? a.library() : Library.empty("");
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            JPanel form = new JPanel(new GridBagLayout());
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = 0;
            c.insets = new Insets(3, 3, 3, 3);
            c.fill = GridBagConstraints.HORIZONTAL;
            name = new JTextField(folder.title(), 28);
            labelled(form, c, "bookmark.folder.name", name);
            in = new JComboBox<>();
            Library inside = new Library("", folder.children());
            for (AddBookmarkDialog.FolderChoice choice : AddBookmarkDialog.folders(library, said)) {
                if (!choice.id().equals(folder.id()) && inside.find(choice.id()).isEmpty()) {
                    in.addItem(choice);
                }
            }
            List<Node.Folder> path = stored.folderPath(folder.id());
            String parent = path.size() > 1 ? path.get(path.size() - 2).id() : BookmarkLibrary.ROOT;
            for (int i = 0; i < in.getItemCount(); i++) {
                if (in.getItemAt(i).id().equals(parent)) {
                    in.setSelectedIndex(i);
                }
            }
            labelled(form, c, "bookmark.folder.in", in);
            c.gridx = 0;
            c.gridwidth = 2;
            form.add(new JSeparator(), c);
            c.gridy++;
            form.add(new JLabel(said.say("bookmark.fields.heading")), c);
            c.gridy++;
            JScrollPane scrolled = new JScrollPane(fields, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                    JScrollPane.HORIZONTAL_SCROLLBAR_NEVER) {
                private static final long serialVersionUID = 1L;

                @Override
                public Dimension getPreferredSize() {
                    Dimension all = fields.getPreferredSize();
                    int bar = all.height > MOST ? getVerticalScrollBar().getPreferredSize().width : 0;
                    return new Dimension(all.width + bar, Math.min(all.height, MOST));
                }

                @Override
                public Dimension getMinimumSize() {
                    return getPreferredSize();
                }
            };
            scrolled.setBorder(BorderFactory.createEmptyBorder());
            scrolled.getVerticalScrollBar().setUnitIncrement(16);
            form.add(scrolled, c);
            c.gridy++;
            addField = button("bookmark.fields.add", () -> {
                Row made = row(Optional.empty(), "", FieldDefinition.TEXT);
                rows.add(made);
                build();
                made.name.requestFocusInWindow();
            });
            JPanel adding = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
            adding.add(addField);
            form.add(adding, c);
            c.gridy++;
            form.add(below, c);
            add(form, BorderLayout.CENTER);

            save = button("bookmark.folder.save", this::save);
            JButton cancel = new JButton(said.say("bookmark.add.cancel.label"));
            cancel.getAccessibleContext().setAccessibleName(said.say("bookmark.add.cancel.a11y"));
            Explain.selfExplanatory(cancel, said.say("bookmark.folder.cancel.explain"));
            cancel.addActionListener(e -> done.run());
            JPanel foot = new JPanel(new BorderLayout(8, 0));
            foot.add(status, BorderLayout.CENTER);
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
            buttons.add(cancel);
            buttons.add(save);
            foot.add(buttons, BorderLayout.EAST);
            add(foot, BorderLayout.SOUTH);

            folder.fields().forEach(d -> rows.add(row(Optional.of(d.id()), d.name(), d.type())));
            removed.addAll(FolderFields.removed(stored, folder.id()));
            build();
        }

        private void labelled(JPanel form, GridBagConstraints c, String stem, JComponent field) {
            JLabel label = new JLabel(said.say(stem + ".label"));
            label.setLabelFor(field);
            c.gridx = 0;
            c.weightx = 0;
            form.add(label, c);
            field.getAccessibleContext().setAccessibleName(said.say(stem + ".a11y"));
            Explain.control(field, said.say(stem + ".hover"), said.say(stem + ".explain"));
            c.gridx = 1;
            c.weightx = 1;
            form.add(field, c);
            c.gridy++;
        }

        private JButton button(String stem, Runnable action) {
            JButton b = new JButton(said.say(stem + ".label"));
            b.getAccessibleContext().setAccessibleName(said.say(stem + ".a11y"));
            Explain.control(b, said.say(stem + ".hover"), said.say(stem + ".explain"));
            b.addActionListener(e -> action.run());
            return b;
        }

        private Row row(Optional<String> id, String named, String type) {
            JTextField text = new JTextField(named, 16);
            text.getAccessibleContext().setAccessibleName(said.say("bookmark.fields.name.a11y"));
            Explain.control(text, said.say("bookmark.fields.name.hover"), said.say("bookmark.fields.name.explain"));
            JComboBox<String> types = new JComboBox<>(new String[] {FieldDefinition.TEXT, FieldDefinition.LINK});
            if (!type.equals(FieldDefinition.TEXT) && !type.equals(FieldDefinition.LINK)) {
                // A later version's type: shown by its own word and kept unless changed.
                types.addItem(type);
            }
            types.setSelectedItem(type);
            types.setRenderer(new DefaultListCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                              boolean selected, boolean focused) {
                    return super.getListCellRendererComponent(l, typeName((String) value), index, selected, focused);
                }
            });
            types.getAccessibleContext().setAccessibleName(said.say("bookmark.fields.type.a11y"));
            Explain.control(types, said.say("bookmark.fields.type.hover"), said.say("bookmark.fields.type.explain"));
            return new Row(id, text, types);
        }

        private String typeName(String type) {
            return type.equals(FieldDefinition.TEXT) ? said.say("bookmark.fields.type.text")
                    : type.equals(FieldDefinition.LINK) ? said.say("bookmark.fields.type.link") : type;
        }

        private void build() {
            fields.removeAll();
            GridBagConstraints c = new GridBagConstraints();
            c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(2, 0, 2, 4);
            for (int i = 0; i < rows.size(); i++) {
                Row row = rows.get(i);
                c.gridy = i;
                c.gridx = 0;
                c.weightx = 1;
                fields.add(row.name, c);
                c.weightx = 0;
                JButton up = button("bookmark.fields.up", () -> shift(row, -1));
                up.setEnabled(i > 0);
                JButton down = button("bookmark.fields.down", () -> shift(row, 1));
                down.setEnabled(i < rows.size() - 1);
                JButton remove = button("bookmark.fields.remove", () -> remove(row));
                for (JComponent part : new JComponent[] {row.type, up, down, remove}) {
                    c.gridx++;
                    fields.add(part, c);
                }
            }
            below.removeAll();
            c = new GridBagConstraints();
            c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(2, 0, 2, 4);
            c.gridy = 0;
            for (FolderFields.Removed r : removed) {
                c.gridx = 0;
                c.weightx = 1;
                below.add(new JLabel(said.say("bookmark.fields.removed", r.last().name(),
                        typeName(r.last().type()), r.bookmarks())), c);
                c.gridx = 1;
                c.weightx = 0;
                JButton back = button("bookmark.fields.back", () -> bringBack(r));
                back.getAccessibleContext().setAccessibleName(
                        said.say("bookmark.fields.back.named", r.last().name()));
                below.add(back, c);
                c.gridy++;
            }
            if (stored.format() < Library.WITH_FIELDS && !rows.isEmpty()) {
                // The first field changes the format the library is kept in (F-6).
                c.gridx = 0;
                c.gridwidth = 2;
                c.weightx = 1;
                below.add(new JLabel("<html><body style='width:330px'>"
                        + said.say("bookmark.fields.upgrade") + "</body></html>"), c);
            }
            revalidate();
            repaint();
            resized.run();
        }

        private void shift(Row row, int by) {
            int at = rows.indexOf(row);
            int to = at + by;
            if (to >= 0 && to < rows.size()) {
                rows.remove(at);
                rows.add(to, row);
                build();
            }
        }

        private void remove(Row row) {
            rows.remove(row);
            row.id.ifPresent(id -> {
                int holding = FolderFields.holding(stored, folder.id(), id);
                String named = row.name.getText().isBlank() ? stored.fields().containsKey(id)
                        ? stored.fields().get(id).name() : id : row.name.getText().strip();
                if (holding > 0) {
                    removed.add(new FolderFields.Removed(id, new juranometria.bookmark.FieldValue.Last(
                            named, (String) row.type.getSelectedItem()), holding));
                }
            });
            build();
        }

        private void bringBack(FolderFields.Removed r) {
            removed.remove(r);
            rows.add(row(Optional.of(r.id()), r.last().name(), r.last().type()));
            build();
        }

        /** Saves the folder, or says why not; package-visible for tests. */
        void save() {
            if (name.getText().isBlank()) {
                refuse(said.say("bookmark.refused.folderName"), name);
                return;
            }
            List<BookmarkLibrary.FieldDraft> drafts = new ArrayList<>();
            Set<String> names = new HashSet<>();
            for (Row row : rows) {
                String named = row.name.getText().strip();
                if (named.isEmpty() && row.id.isEmpty()) {
                    continue;
                }
                if (named.isEmpty()) {
                    refuse(said.say("bookmark.refused.fieldName"), row.name);
                    return;
                }
                if (!names.add(named.toLowerCase(Locale.ROOT))) {
                    refuse(said.say("bookmark.refused.fieldTwice", named), row.name);
                    return;
                }
                drafts.add(new BookmarkLibrary.FieldDraft(row.id, named, (String) row.type.getSelectedItem()));
            }
            try {
                String expected = juranometria.bookmark.BookmarkDocument.version(folder);
                while (true) {
                    try {
                        library.updateFolder(folder.id(), name.getText().strip(),
                                ((AddBookmarkDialog.FolderChoice) in.getSelectedItem()).id(), drafts,
                                expected);
                        break;
                    } catch (BookmarkLibrary.StaleEdit stale) {
                        // Changed since this dialog opened: nothing was saved, the draft stays.
                        if (StaleEditNotice.ask(this, said, library, folder.id())
                                != StaleEditNotice.Choice.SAVE_MINE) {
                            refuse(said.say("bookmark.stale.kept"), name);
                            return;
                        }
                        expected = stale.current();
                    }
                }
                done.run();
            } catch (IOException | IllegalArgumentException | IllegalStateException refused) {
                refuse(said.say("bookmark.refused.notsaved", refused.getMessage()), name);
            }
        }

        private void refuse(String why, JComponent at) {
            status.setText(why);
            status.getAccessibleContext().setAccessibleName(why);
            at.requestFocusInWindow();
        }

        // What a reader does in the list, for tests.

        void typeName(int row, String named) {
            rows.get(row).name.setText(named);
        }

        void chooseType(int row, String type) {
            rows.get(row).type.setSelectedItem(type);
        }
    }
}
