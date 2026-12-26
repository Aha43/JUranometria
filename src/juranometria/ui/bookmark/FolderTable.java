package juranometria.ui.bookmark;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.ChartTime;
import juranometria.bookmark.FieldValue;
import juranometria.bookmark.Library;
import juranometria.bookmark.LibraryState;
import juranometria.bookmark.Node;
import juranometria.bookmark.Subject;
import juranometria.ui.Explain;
import juranometria.ui.language.InterfaceText;

/**
 * A folder's bookmarks as a table (#758, ruled on #757): one row for each
 * bookmark in the folder and the folders inside it, newest saved time
 * first, with the folder's fields as columns.
 *
 * <p>Choosing a row never moves the chart: it shows the row's details,
 * and Open is a separate act. The table reads the library and writes
 * nothing; what a reader arranges - which columns, which order - lasts
 * for the session and is no part of the library.
 */
public final class FolderTable extends JDialog {

    private static final long serialVersionUID = 1L;

    /** What the table needs from the Bookmarks tab, so both say the same of a bookmark. */
    interface Source {
        /** A row's details, in the interface's words: a bookmark's, or an object's inside an observation. */
        String describe(FolderRows.Row row);

        /** The row's links that can be opened: the field's name as shown, and its text. */
        List<Link> links(FolderRows.Row row);

        /** Opens the row's bookmark or object on the chart and says what became of it. */
        String open(FolderRows.Row row);
    }

    /** One link a bookmark holds. */
    record Link(String named, String value) {
    }

    /** What a reader arranged, kept while the application runs. */
    static final class Settings {
        /** The keys of the columns shown; null until the reader changes the first columns. */
        Set<String> shown;
        /** The column sorted by, and its direction. */
        String sortedBy = Content.TIME;
        SortOrder order = SortOrder.DESCENDING;
        /** Whether the objects inside the observations have rows of their own (#765, S-5); off at first. */
        boolean objects;
    }

    /** How the table window stands to blocking dialogs: outside them. */
    static final ModalExclusionType BESIDE_DIALOGS = ModalExclusionType.APPLICATION_EXCLUDE;

    private FolderTable(Window owner, InterfaceText said, Content content) {
        super(owner, content.title(), ModalityType.MODELESS);
        // A blocking dialog never blocks the table. A blocked window can still be brought in front of the
        // dialog that blocks it, by coming back to the application with a click on it, and nothing then
        // answers; the table only reads, so it stays in use, and its one action on the chart yields.
        setModalExclusionType(BESIDE_DIALOGS);
        getAccessibleContext().setAccessibleName(content.title());
        getAccessibleContext().setAccessibleDescription(said.say("bookmark.table.explain"));
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        content.done = this::dispose;
        content.retitled = this::setTitle;
        setContentPane(content);
        getRootPane().registerKeyboardAction(event -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                content.close();
            }
        });
        pack();
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(getWidth(), screen.width - 80), Math.min(getHeight(), screen.height - 120));
        setLocationRelativeTo(owner);
    }

    /** Brings an open blocking dialog forward; false when there is none. */
    private static boolean raisedTheBlockingDialog() {
        for (Window w : Window.getWindows()) {
            if (w instanceof Dialog d && d.isShowing() && d.isModal()) {
                d.toFront();
                return true;
            }
        }
        return false;
    }

    static void open(Window owner, InterfaceText said, BookmarkLibrary library, String folderId,
                     Source source, Function<Subject, String> nameOf, Links links, Settings settings) {
        new FolderTable(owner, said, new Content(said, library, folderId, source, nameOf, links, settings))
                .setVisible(true);
    }

    /** One column: a stable key, its heading, and what a row shows in it. */
    private record Column(String key, String heading, Function<FolderRows.Row, Object> value) {
    }

    /** The table's content, apart from its window, so it can be photographed and tested. */
    static final class Content extends JPanel {

        private static final long serialVersionUID = 1L;

        /** The table's own columns; a column's key is its name here. */
        private enum Own { TITLE, IN_OBSERVATION, TIME, TIME_IS, FOLDER, MAIN }

        static final String TITLE = Own.TITLE.name();
        static final String IN_OBSERVATION = Own.IN_OBSERVATION.name();
        static final String TIME = Own.TIME.name();
        static final String TIME_IS = Own.TIME_IS.name();
        static final String FOLDER = Own.FOLDER.name();
        static final String MAIN = Own.MAIN.name();
        private static final String FIELD = "field:";

        private static final DateTimeFormatter MINUTE =
                DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm", Locale.ROOT).withZone(ZoneOffset.UTC);

        private final InterfaceText said;
        private final BookmarkLibrary library;
        private final String folderId;
        private final Source source;
        /** Whether a blocking dialog is open; it is then brought forward and the chart is left alone. */
        BooleanSupplier yields = FolderTable::raisedTheBlockingDialog;
        private final Function<Subject, String> nameOf;
        private final Links links;
        private final Settings settings;
        private final Runnable unsubscribe;

        final Model model = new Model();
        final JTable table = new JTable(model);
        private final JScrollPane scroll = new JScrollPane(table);
        final TableRowSorter<Model> sorter = new TableRowSorter<>(model);
        final JLabel head = new JLabel(" ");
        final JLabel more = new JLabel(" ");
        final JLabel message = new JLabel(" ");
        final JTextArea details = new JTextArea(6, 60);
        final JPanel linkRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 4, 0));
        final JButton columns;
        /** Gives the objects inside the observations rows of their own, for the session (#765). */
        final javax.swing.JCheckBox showObjects;
        final JButton open;
        final JButton copyRow;
        final JButton copyTable;
        final JButton close;

        /** Where copied text goes: the system clipboard, or a test's record. */
        Consumer<String> clipboard = text -> Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(text), null);
        Runnable done = () -> { };
        Consumer<String> retitled = title -> { };

        /** Every column the table can show now, in their first order. */
        private List<Column> offered = List.of();
        /** The fields of folders inside this one, for the Columns menu. */
        private List<FolderRows.Below> below = List.of();
        private List<FolderFields.InReach> here = List.of();
        private String folderTitle = "";

        Content(InterfaceText said, BookmarkLibrary library, String folderId, Source source,
                Function<Subject, String> nameOf, Links links, Settings settings) {
            super(new BorderLayout(0, 8));
            this.said = said;
            this.library = library;
            this.folderId = folderId;
            this.source = source;
            this.nameOf = nameOf;
            this.links = links;
            this.settings = settings;
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            table.setFillsViewportHeight(true);
            table.setRowSorter(sorter);
            table.setDefaultRenderer(Object.class, new Cells());
            table.getAccessibleContext().setAccessibleName(said.say("bookmark.table.table.a11y"));
            Explain.control(table, said.say("bookmark.table.table.hover"), said.say("bookmark.table.table.explain"));
            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    chosenChanged();
                }
            });
            table.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "openBookmark");
            table.getActionMap().put("openBookmark", new javax.swing.AbstractAction() {
                private static final long serialVersionUID = 1L;

                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    openChosen();
                }
            });
            sorter.addRowSorterListener(e -> rememberSort());

            columns = button("bookmark.table.columns", this::showColumns);
            open = button("bookmark.table.open", this::openChosen);
            copyRow = button("bookmark.table.copyRow", this::copyChosen);
            copyTable = button("bookmark.table.copyTable", this::copyAll);
            close = button("bookmark.table.close", () -> done.run());

            showObjects = new javax.swing.JCheckBox(said.say("bookmark.table.objects.label"), settings.objects);
            showObjects.getAccessibleContext().setAccessibleName(said.say("bookmark.table.objects.a11y"));
            Explain.control(showObjects, said.say("bookmark.table.objects.hover"),
                    said.say("bookmark.table.objects.explain"));
            showObjects.addActionListener(e -> showObjects(showObjects.isSelected()));

            JPanel top = new JPanel(new BorderLayout(8, 0));
            top.add(head, BorderLayout.CENTER);
            JPanel choices = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
            choices.add(showObjects);
            choices.add(columns);
            top.add(choices, BorderLayout.EAST);

            details.setEditable(false);
            details.setLineWrap(true);
            details.setWrapStyleWord(true);
            details.setOpaque(false);
            details.getAccessibleContext().setAccessibleName(said.say("bookmark.details.a11y"));
            Explain.selfExplanatory(details, said.say("bookmark.table.details.explain"));
            JPanel detailsBox = new JPanel(new BorderLayout(0, 4));
            detailsBox.setBorder(BorderFactory.createTitledBorder(said.say("bookmark.details.title")));
            detailsBox.add(details, BorderLayout.CENTER);
            detailsBox.add(linkRow, BorderLayout.SOUTH);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING, 4, 0));
            actions.add(open);
            actions.add(copyRow);
            actions.add(copyTable);
            actions.add(Box.createHorizontalStrut(16));
            actions.add(close);

            JPanel south = new JPanel();
            south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
            for (JComponent c : List.of(more, detailsBox, message, actions)) {
                c.setAlignmentX(Component.LEFT_ALIGNMENT);
                south.add(c);
                south.add(Box.createVerticalStrut(4));
            }
            more.setEnabled(false);

            add(top, BorderLayout.NORTH);
            add(scroll, BorderLayout.CENTER);
            add(south, BorderLayout.SOUTH);

            unsubscribe = library.onChange(() -> SwingUtilities.invokeLater(this::refresh));
            refresh();
        }

        /** Stops following the library. */
        void close() {
            unsubscribe.run();
        }

        String title() {
            return said.say("bookmark.table.title", folderTitle);
        }

        private JButton button(String stem, Runnable run) {
            JButton b = new JButton(said.say(stem + ".label"));
            b.getAccessibleContext().setAccessibleName(said.say(stem + ".a11y"));
            Explain.control(b, said.say(stem + ".hover"), said.say(stem + ".explain"));
            b.addActionListener(e -> run.run());
            return b;
        }

        /** Reads the library again, keeping the chosen bookmark while it is still in the subtree (T-8). */
        void refresh() {
            String chosenId = chosen().map(r -> r.bookmark().id()).orElse(null);
            Optional<Library> now = library.state() instanceof LibraryState.Available a
                    ? Optional.of(a.library()) : Optional.empty();
            Optional<List<Node>> children = now.flatMap(l -> FolderRows.children(l, folderId));
            boolean there = children.isPresent();
            List<FolderRows.Row> rows = List.of();
            if (there) {
                Library l = now.get();
                folderTitle = BookmarkLibrary.ROOT.equals(folderId) ? said.say("bookmark.root")
                        : ((Node.Folder) l.find(folderId).orElseThrow()).title();
                here = FolderFields.in(l, folderId, said.say("bookmark.root"));
                below = FolderRows.below(l, folderId);
                rows = FolderRows.rows(l, folderId, settings.objects);
                int objects = settings.objects ? FolderRows.objects(l, folderId) : 0;
                head.setText(settings.objects
                        ? said.say("bookmark.table.head.objects", folderTitle, rows.size() - objects, objects)
                        : said.say("bookmark.table.head", folderTitle, rows.size()));
            } else {
                here = List.of();
                below = List.of();
                head.setText(said.say("bookmark.table.gone", folderTitle));
            }
            retitled.accept(title());
            head.getAccessibleContext().setAccessibleName(head.getText());
            columns.setEnabled(there);
            showObjects.setEnabled(there);
            copyTable.setEnabled(there);
            arrange(rows);
            if (chosenId != null) {
                select(chosenId);
            }
            chosenChanged();
        }

        /** Sets the columns and rows; the columns are rebuilt only when their set changed. */
        private void arrange(List<FolderRows.Row> rows) {
            offered = offer();
            Set<String> shown = shownKeys();
            List<Column> next = offered.stream().filter(c -> shown.contains(c.key())).toList();
            List<String> before = model.columns.stream().map(c -> c.key() + "\u0000" + c.heading()).toList();
            List<String> after = next.stream().map(c -> c.key() + "\u0000" + c.heading()).toList();
            model.rows = rows;
            if (!before.equals(after)) {
                model.columns = next;
                model.fireTableStructureChanged();
                for (int c = 0; c < next.size(); c++) {
                    sorter.setComparator(c, comparator(c));
                }
                widths();
                applySort();
            } else {
                model.fireTableDataChanged();
            }
            long hidden = below.stream().filter(b -> !shown.contains(FIELD + b.field().id())).count();
            more.setText(hidden == 0 ? " " : said.say("bookmark.table.more", hidden));
            more.getAccessibleContext().setAccessibleName(more.getText().isBlank() ? null : more.getText());
        }

        /** The first columns: Title, the time, what the time is, the folder, the main object, and the folder's fields. */
        private Set<String> firstColumns() {
            Set<String> first = new LinkedHashSet<>(List.of(TITLE, IN_OBSERVATION, TIME, TIME_IS, FOLDER, MAIN));
            here.forEach(f -> first.add(FIELD + f.field().id()));
            return first;
        }

        private Set<String> shownKeys() {
            Set<String> shown = new LinkedHashSet<>(settings.shown == null ? firstColumns() : settings.shown);
            shown.add(TITLE);
            return shown;
        }

        /** Every column on offer; two fields of one name among those shown are told apart by their folders. */
        private List<Column> offer() {
            List<Column> out = new ArrayList<>();
            out.add(new Column(TITLE, said.say("bookmark.table.column.title"), r -> r.bookmark().title()));
            if (settings.objects) {
                // Only while objects have rows: it says which observation each is in, however the rows are sorted.
                out.add(new Column(IN_OBSERVATION, said.say("bookmark.table.column.inObservation"),
                        r -> r.held().map(h -> h.observation().title()).orElse("")));
            }
            out.add(new Column(TIME, said.say("bookmark.table.column.time"),
                    r -> r.bookmark().time().<Object>map(ChartTime::instant).orElse("")));
            out.add(new Column(TIME_IS, said.say("bookmark.table.column.timeIs"),
                    r -> r.bookmark().time().map(t -> said.say(t.purpose() == ChartTime.Purpose.EVENT
                            ? "bookmark.table.time.event" : "bookmark.table.time.observation")).orElse("")));
            out.add(new Column(FOLDER, said.say("bookmark.table.column.folder"),
                    r -> String.join(" \u25b8 ", r.path())));
            out.add(new Column(MAIN, said.say("bookmark.table.column.main"),
                    r -> r.bookmark().primary().map(nameOf).orElse("")));
            Set<String> shown = shownKeys();
            Map<String, Integer> names = new HashMap<>();
            here.stream().filter(f -> shown.contains(FIELD + f.field().id()))
                    .forEach(f -> names.merge(f.field().name().toLowerCase(Locale.ROOT), 1, Integer::sum));
            below.stream().filter(b -> shown.contains(FIELD + b.field().id()))
                    .forEach(b -> names.merge(b.field().name().toLowerCase(Locale.ROOT), 1, Integer::sum));
            for (FolderFields.InReach f : here) {
                out.add(field(f.field().id(), f.field().name(), f.folder(), names));
            }
            for (FolderRows.Below b : below) {
                out.add(field(b.field().id(), b.field().name(), String.join(" \u25b8 ", b.path()), names));
            }
            return out;
        }

        private Column field(String id, String name, String folder, Map<String, Integer> names) {
            boolean shared = names.getOrDefault(name.toLowerCase(Locale.ROOT), 0) > 1;
            return new Column(FIELD + id, shared ? said.say("bookmark.table.field.named", name, folder) : name,
                    r -> r.bookmark().values().stream().filter(v -> v.fieldId().equals(id))
                            .map(FieldValue::value).findFirst().orElse(""));
        }

        /** Blanks last in either direction (T-5); otherwise the instant, or the natural order of the text. */
        private Comparator<Object> comparator(int column) {
            return (a, b) -> {
                boolean blankA = blank(a);
                boolean blankB = blank(b);
                if (blankA || blankB) {
                    boolean descending = sorter.getSortKeys().stream()
                            .anyMatch(k -> k.getColumn() == column && k.getSortOrder() == SortOrder.DESCENDING);
                    int last = Boolean.compare(blankA, blankB);
                    return descending ? -last : last;
                }
                if (a instanceof Instant x && b instanceof Instant y) {
                    return x.compareTo(y);
                }
                return NaturalOrder.INSTANCE.compare(a.toString(), b.toString());
            };
        }

        private static boolean blank(Object value) {
            return value == null || value.toString().isBlank();
        }

        private void applySort() {
            for (int c = 0; c < model.columns.size(); c++) {
                if (model.columns.get(c).key().equals(settings.sortedBy)) {
                    sorter.setSortKeys(List.of(new RowSorter.SortKey(c, settings.order)));
                    return;
                }
            }
            sorter.setSortKeys(List.of());
        }

        private void rememberSort() {
            List<? extends RowSorter.SortKey> keys = sorter.getSortKeys();
            if (!keys.isEmpty() && keys.get(0).getColumn() < model.columns.size()) {
                settings.sortedBy = model.columns.get(keys.get(0).getColumn()).key();
                settings.order = keys.get(0).getSortOrder();
            }
        }

        /** Each column as wide as its heading and its texts ask, within a bound; a long address is cut in its cell. */
        private void widths() {
            for (int c = 0; c < table.getColumnCount(); c++) {
                int width = table.getTableHeader().getDefaultRenderer().getTableCellRendererComponent(
                        table, table.getColumnName(c), false, false, -1, c).getPreferredSize().width + 28;
                for (int r = 0; r < table.getRowCount(); r++) {
                    width = Math.max(width, table.prepareRenderer(table.getCellRenderer(r, c), r, c)
                            .getPreferredSize().width + 12);
                }
                table.getColumnModel().getColumn(c).setPreferredWidth(Math.min(width, c == 0 ? 260 : 200));
            }
            int total = 0;
            for (int c = 0; c < table.getColumnCount(); c++) {
                total += table.getColumnModel().getColumn(c).getPreferredWidth();
            }
            table.setPreferredScrollableViewportSize(new Dimension(Math.max(520, Math.min(total, 1200)),
                    table.getRowHeight() * Math.max(6, Math.min(model.rows.size(), 18))));
        }

        /** The chosen row; empty if none. */
        Optional<FolderRows.Row> chosen() {
            int view = table.getSelectedRow();
            return view < 0 || view >= table.getRowCount() ? Optional.empty()
                    : Optional.of(model.rows.get(table.convertRowIndexToModel(view)));
        }

        /** Chooses the row of this bookmark, if it is in the table. */
        void select(String bookmarkId) {
            for (int r = 0; r < model.rows.size(); r++) {
                if (model.rows.get(r).bookmark().id().equals(bookmarkId)) {
                    int view = table.convertRowIndexToView(r);
                    table.getSelectionModel().setSelectionInterval(view, view);
                    table.scrollRectToVisible(table.getCellRect(view, 0, true));
                    return;
                }
            }
            table.clearSelection();
        }

        private void chosenChanged() {
            Optional<FolderRows.Row> row = chosen();
            open.setEnabled(row.isPresent());
            copyRow.setEnabled(row.isPresent());
            details.setText(row.map(source::describe).orElse(said.say("bookmark.table.details.none")));
            details.setCaretPosition(0);
            linkRow.removeAll();
            row.ifPresent(r -> {
                for (Link link : source.links(r)) {
                    JButton go = new JButton(said.say("bookmark.fields.openNamed.label", link.named()));
                    go.getAccessibleContext().setAccessibleName(said.say("bookmark.fields.open.a11y", link.named()));
                    FieldsSection.offer(said, links, go, link.value());
                    go.addActionListener(pressed -> links.open(Links.address(link.value()).orElseThrow(), taken -> {
                        if (!taken) {
                            say(said.say("bookmark.fields.open.failed"));
                        }
                    }));
                    linkRow.add(go);
                }
            });
            linkRow.setVisible(linkRow.getComponentCount() > 0);
            linkRow.revalidate();
            linkRow.repaint();
        }

        /** Opens the chosen bookmark on the chart: the one act here that moves it (T-6). */
        void openChosen() {
            if (yields.getAsBoolean()) {
                return;
            }
            chosen().ifPresent(r -> say(source.open(r)));
        }

        private void say(String sentence) {
            message.setText("<html>" + sentence.replace("&", "&amp;").replace("<", "&lt;") + "</html>");
            message.getAccessibleContext().setAccessibleName(sentence);
        }

        /** The Columns menu: the first columns, then the fields of the folders inside, each under its folder. */
        JPopupMenu columnsMenu() {
            JPopupMenu menu = new JPopupMenu();
            menu.getAccessibleContext().setAccessibleName(said.say("bookmark.table.columns.a11y"));
            Set<String> shown = shownKeys();
            for (Column c : offered) {
                if (!c.key().startsWith(FIELD) && !c.key().equals(TITLE)) {
                    menu.add(item(c.heading(), c.key(), shown));
                }
            }
            if (!here.isEmpty()) {
                menu.addSeparator();
                menu.add(group(said.say("bookmark.table.columns.own", folderTitle)));
                here.forEach(f -> menu.add(item(f.named(), FIELD + f.field().id(), shown)));
            }
            String last = null;
            for (FolderRows.Below b : below) {
                if (!b.folderId().equals(last)) {
                    menu.addSeparator();
                    menu.add(group(said.say("bookmark.table.columns.inside", String.join(" \u25b8 ", b.path()))));
                    last = b.folderId();
                }
                menu.add(item(b.field().name(), FIELD + b.field().id(), shown));
            }
            menu.addSeparator();
            JMenuItem restore = new JMenuItem(said.say("bookmark.table.columns.restore.label"));
            restore.getAccessibleContext().setAccessibleName(said.say("bookmark.table.columns.restore.label"));
            Explain.selfExplanatory(restore, said.say("bookmark.table.columns.restore.explain"));
            restore.addActionListener(e -> {
                settings.shown = null;
                settings.sortedBy = TIME;
                settings.order = SortOrder.DESCENDING;
                model.columns = List.of();
                refresh();
            });
            menu.add(restore);
            return menu;
        }

        private JMenuItem group(String heading) {
            JMenuItem g = new JMenuItem(heading);
            g.setEnabled(false);
            g.getAccessibleContext().setAccessibleName(heading);
            Explain.selfExplanatory(g, said.say("bookmark.table.columns.group.explain"));
            return g;
        }

        private JCheckBoxMenuItem item(String heading, String key, Set<String> shown) {
            JCheckBoxMenuItem item = new JCheckBoxMenuItem(heading, shown.contains(key));
            item.getAccessibleContext().setAccessibleName(heading);
            Explain.selfExplanatory(item, said.say("bookmark.table.columns.item.explain", heading));
            item.addActionListener(e -> show(key, item.isSelected()));
            return item;
        }

        /**
         * Gives the objects rows of their own, or takes them away, for the
         * session. The column that names their observation comes with them
         * and goes with them; it can be hidden like any other.
         */
        void showObjects(boolean on) {
            settings.objects = on;
            if (on && settings.shown != null) {
                settings.shown.add(IN_OBSERVATION);
            }
            if (showObjects.isSelected() != on) {
                showObjects.setSelected(on);
            }
            refresh();
        }

        /** Shows or hides a column for the session (T-9); Title stays. */
        void show(String key, boolean visible) {
            Set<String> shown = new LinkedHashSet<>(shownKeys());
            if (visible) {
                shown.add(key);
            } else if (!key.equals(TITLE)) {
                shown.remove(key);
            }
            settings.shown = shown;
            refresh();
        }

        private void showColumns() {
            columnsMenu().show(columns, 0, columns.getHeight());
        }

        /** The shown columns in their displayed order, tab-separated, one line a row (T-7). */
        String text(boolean headers, List<Integer> viewRows) {
            StringBuilder out = new StringBuilder();
            if (headers) {
                line(out, c -> table.getColumnName(c));
            }
            for (int row : viewRows) {
                line(out, c -> shown(table.getValueAt(row, c)));
            }
            return out.toString();
        }

        private void line(StringBuilder out, Function<Integer, String> cell) {
            for (int c = 0; c < table.getColumnCount(); c++) {
                out.append(c == 0 ? "" : "\t").append(oneLine(cell.apply(c)));
            }
            out.append('\n');
        }

        /** A cell's text with its tabs and line breaks made spaces, so a row is one line and a cell one cell. */
        private static String oneLine(String text) {
            StringBuilder out = new StringBuilder(text.length());
            boolean gap = false;
            for (char ch : text.toCharArray()) {
                boolean breaks = ch == '\t' || ch == '\r' || ch == '\n';
                if (!breaks) {
                    out.append(ch);
                } else if (!gap) {
                    out.append(' ');
                }
                gap = breaks;
            }
            return out.toString();
        }

        private void copyChosen() {
            int view = table.getSelectedRow();
            if (view >= 0) {
                clipboard.accept(text(false, List.of(view)));
                say(said.say("bookmark.table.copied.row"));
            }
        }

        private void copyAll() {
            List<Integer> all = new ArrayList<>();
            for (int r = 0; r < table.getRowCount(); r++) {
                all.add(r);
            }
            clipboard.accept(text(true, all));
            say(said.say("bookmark.table.copied.table", all.size()));
        }

        /** A cell as the table shows it: a time to the minute, anything else as it is. */
        private static String shown(Object value) {
            return value == null ? "" : value instanceof Instant i ? MINUTE.format(i) : value.toString();
        }

        /** The rows and the columns shown. */
        final class Model extends AbstractTableModel {

            private static final long serialVersionUID = 1L;

            private transient List<Column> columns = List.of();
            private transient List<FolderRows.Row> rows = List.of();

            @Override
            public int getRowCount() {
                return rows.size();
            }

            @Override
            public int getColumnCount() {
                return columns.size();
            }

            @Override
            public String getColumnName(int column) {
                return columns.get(column).heading();
            }

            @Override
            public Object getValueAt(int row, int column) {
                return columns.get(column).value().apply(rows.get(row));
            }

            /** The key of a column, for tests. */
            String key(int column) {
                return columns.get(column).key();
            }
        }

        /** Shows a time to the minute; the saved instant itself is what sorts. */
        private static final class Cells extends DefaultTableCellRenderer {

            private static final long serialVersionUID = 1L;

            @Override
            protected void setValue(Object value) {
                setText(shown(value));
            }
        }
    }

    /** A table drawn without a window is given its headings here; in a window the table sets them itself. */
    static void headingsWithoutWindow(Content content) {
        content.scroll.setColumnHeaderView(content.table.getTableHeader());
    }

    /** The Columns menu of a table made by {@link BookmarksPanel#tableForStudy}, for photographs and studies. */
    public static JPopupMenu columnsMenuForStudy(JComponent table) {
        return ((Content) table).columnsMenu();
    }

    /** What Copy Table would copy from a table made by {@link BookmarksPanel#tableForStudy}: headings and rows as shown. */
    public static String textForStudy(JComponent table) {
        Content content = (Content) table;
        List<Integer> all = new ArrayList<>();
        for (int r = 0; r < content.table.getRowCount(); r++) {
            all.add(r);
        }
        return content.text(true, all);
    }

    /** The columns' first order and names, for studies. */
    static Map<String, String> headings(Content content) {
        Map<String, String> out = new LinkedHashMap<>();
        for (int c = 0; c < content.table.getColumnCount(); c++) {
            out.put(content.model.key(content.table.convertColumnIndexToModel(c)), content.table.getColumnName(c));
        }
        return out;
    }
}
