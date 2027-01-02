package juranometria.ui.bookmark;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTree;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;

import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.ChartTime;
import juranometria.bookmark.Library;
import juranometria.bookmark.LibraryState;
import juranometria.bookmark.Node;
import juranometria.bookmark.ObservedObject;
import juranometria.bookmark.Subject;
import juranometria.ui.Explain;
import juranometria.ui.language.InterfaceText;

/**
 * The Bookmarks tab of the Controller (#681 stage 3; rulings of
 * 2026-11-02 on #497): the whole library as a tree under the permanent
 * root *Bookmarks* / *Bokmerker*, the details of the chosen entry -
 * choosing never opens - and the actions Open, Edit..., Delete...,
 * New Folder..., Move up and Move down. A timed bookmark is marked ◷; a
 * record this version cannot use is marked ⚠ with words, shows its
 * reasons, and can only be deleted. Enter opens; Delete asks. A folder's
 * deletion keeps its contents in its parent unless the reader explicitly
 * chooses to delete them.
 */
public final class BookmarksPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    /** The tab's stable id in the Controller. */
    public static final String TAB = "bookmarks";

    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss 'UTC'", Locale.ROOT).withZone(ZoneOffset.UTC);

    /** What the panel needs from the application, beyond the library. */
    public interface Host {
        /** Opens the bookmark on the chart and says what became of its subjects. */
        BookmarkOpener.Report open(Node.Bookmark bookmark);

        /** The chart's view and context now, for Edit. */
        BookmarkCapture.Proposal now();
    }

    private final InterfaceText said;
    private final BookmarkLibrary library;
    private final Host host;
    private final Function<Subject, String> nameOf;
    final JTree tree;
    final JTextArea details;
    /** One button for each of the chosen bookmark's links (#753). */
    final JPanel linkRow;
    final JLabel message;
    final JButton open;
    final JButton edit;
    final JButton delete;
    final JButton newFolder;
    final JButton up;
    final JButton down;
    final JButton libraryMenu;
    /** Opens the chosen folder's bookmarks as a table (#758). */
    final JButton table;
    /** Adds an object inside the chosen observation (#766). */
    final JButton addObject;
    /** What a reader arranged in each folder's table, while the application runs. */
    private final java.util.Map<String, FolderTable.Settings> tableSettings = new java.util.HashMap<>();
    private final JPanel body;
    private final JPanel unavailable;
    private final JPanel south;

    public BookmarksPanel(InterfaceText said, BookmarkLibrary library, Host host,
                          Function<Subject, String> nameOf) {
        super(new BorderLayout(0, 6));
        this.said = said;
        this.library = library;
        this.host = host;
        this.nameOf = nameOf;
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        tree = new JTree(new DefaultTreeModel(new DefaultMutableTreeNode(said.say("bookmark.root"))));
        tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
        tree.setVisibleRowCount(12);
        tree.setCellRenderer(new Renderer());
        tree.getAccessibleContext().setAccessibleName(said.say("bookmark.tree.a11y"));
        Explain.control(tree, said.say("bookmark.tree.hover"), said.say("bookmark.tree.explain"));
        tree.addTreeSelectionListener(e -> chosenChanged());
        tree.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "openBookmark");
        tree.getActionMap().put("openBookmark", action(this::openChosen));
        tree.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "deleteBookmark");
        tree.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "deleteBookmark");
        tree.getActionMap().put("deleteBookmark", action(this::deleteChosen));
        tree.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2
                        && (chosen().orElse(null) instanceof Node.Bookmark || chosenObject().isPresent())) {
                    openChosen();
                }
            }
        });

        details = new JTextArea(6, 28);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setOpaque(false);
        details.getAccessibleContext().setAccessibleName(said.say("bookmark.details.a11y"));
        Explain.selfExplanatory(details, said.say("bookmark.details.explain"));
        JPanel detailsBox = new JPanel(new BorderLayout());
        detailsBox.setBorder(BorderFactory.createTitledBorder(said.say("bookmark.details.title")));
        detailsBox.add(details, BorderLayout.CENTER);
        linkRow = new JPanel(new GridLayout(0, 1, 0, 4));
        detailsBox.add(linkRow, BorderLayout.SOUTH);

        message = new JLabel(" ");

        open = button("bookmark.open", this::openChosen);
        edit = button("bookmark.edit", this::editChosen);
        delete = button("bookmark.delete", this::deleteChosen);
        newFolder = button("bookmark.newFolder", this::newFolder);
        up = button("bookmark.up", () -> shift(-1));
        down = button("bookmark.down", () -> shift(1));
        libraryMenu = button("bookmark.library", this::showLibraryMenu);
        table = button("bookmark.table", this::showTable);
        addObject = button("bookmark.object.add", this::addObject);
        JPanel actions = new JPanel(new GridLayout(3, 1, 0, 4));
        JPanel first = new JPanel(new FlowLayout(FlowLayout.LEADING, 4, 0));
        first.add(open);
        first.add(edit);
        first.add(delete);
        JPanel second = new JPanel(new FlowLayout(FlowLayout.LEADING, 4, 0));
        second.add(newFolder);
        second.add(up);
        second.add(down);
        // The library's own actions on a row of their own, so the
        // Controller's narrow width never hides them.
        JPanel third = new JPanel(new FlowLayout(FlowLayout.LEADING, 4, 0));
        third.add(libraryMenu);
        third.add(table);
        third.add(addObject);
        actions.add(first);
        actions.add(second);
        actions.add(third);

        south = new JPanel();
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        detailsBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        message.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        south.add(detailsBox);
        south.add(message);
        south.add(actions);

        body = new JPanel(new BorderLayout(0, 6));
        body.add(new JScrollPane(tree), BorderLayout.CENTER);
        body.add(south, BorderLayout.SOUTH);
        unavailable = new JPanel(new BorderLayout());

        library.onChange(() -> SwingUtilities.invokeLater(this::rebuild));
        rebuild();
    }

    private javax.swing.Action action(Runnable run) {
        return new javax.swing.AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                run.run();
            }
        };
    }

    private JButton button(String stem, Runnable run) {
        JButton b = new JButton(said.say(stem + ".label"));
        b.getAccessibleContext().setAccessibleName(said.say(stem + ".a11y"));
        Explain.control(b, said.say(stem + ".hover"), said.say(stem + ".explain"));
        b.addActionListener(e -> run.run());
        return b;
    }

    /** Rebuilds the tree from the library, keeping the chosen entry and the open folders. */
    void rebuild() {
        removeAll();
        switch (library.state()) {
            case LibraryState.Available a -> {
                String chosenId = chosen().map(Node::id)
                        .or(() -> chosenObject().map(h -> h.object().id())).orElse(null);
                Set<String> expanded = expandedIds();
                boolean first = tree.getRowCount() <= 1 && expanded.isEmpty();
                DefaultMutableTreeNode root = new DefaultMutableTreeNode(said.say("bookmark.root"));
                fill(root, a.library().root());
                tree.setModel(new DefaultTreeModel(root));
                for (int row = 0; row < tree.getRowCount(); row++) {
                    TreePath path = tree.getPathForRow(row);
                    Object node = ((DefaultMutableTreeNode) path.getLastPathComponent()).getUserObject();
                    if (path.getPathCount() == 1 || first
                            || (node instanceof Node n && expanded.contains(n.id()))) {
                        tree.expandRow(row);
                    }
                }
                if (chosenId != null) {
                    select(chosenId);
                }
                if (message.getParent() != south) {
                    south.add(message, 1);
                }
                add(body, BorderLayout.CENTER);
            }
            case LibraryState.Newer n -> showUnavailable(said.say("bookmark.state.newer"), List.of());
            case LibraryState.Unreadable u -> {
                List<JButton> ways = new ArrayList<>();
                u.backup().ifPresent(offer -> ways.add(button("bookmark.recover", () -> recover(offer))));
                ways.add(button("bookmark.restore", this::restoreFromFile));
                showUnavailable(said.say("bookmark.state.unreadable")
                        + u.backup().map(offer -> " " + said.say("bookmark.state.backup",
                                offer.bookmarks(), offer.folders(), WHEN.format(offer.written()))).orElse(""), ways);
            }
        }
        chosenChanged();
        revalidate();
        repaint();
    }

    private void showUnavailable(String sentence, List<JButton> ways) {
        unavailable.removeAll();
        JTextArea words = new JTextArea(sentence);
        words.setEditable(false);
        words.setLineWrap(true);
        words.setWrapStyleWord(true);
        words.setOpaque(false);
        words.getAccessibleContext().setAccessibleName(sentence);
        unavailable.add(words, BorderLayout.NORTH);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEADING, 4, 4));
        for (JButton way : ways) {
            row.add(way);
        }
        unavailable.add(row, BorderLayout.CENTER);
        unavailable.add(message, BorderLayout.SOUTH);
        add(unavailable, BorderLayout.CENTER);
    }

    /** How a file is chosen: the system's chooser, or a test's answer. */
    interface Chooser {
        /** A file to write the export to, starting from a suggested name; empty if cancelled. */
        Optional<java.nio.file.Path> save(Component parent, String suggested);

        /** A file to restore from; empty if cancelled. */
        Optional<java.nio.file.Path> open(Component parent);
    }

    Chooser chooser = new Chooser() {
        @Override
        public Optional<java.nio.file.Path> save(Component parent, String suggested) {
            javax.swing.JFileChooser c = new javax.swing.JFileChooser();
            c.setDialogTitle(said.say("bookmark.export.title"));
            c.setSelectedFile(new java.io.File(suggested));
            return c.showSaveDialog(parent) == javax.swing.JFileChooser.APPROVE_OPTION
                    ? Optional.of(c.getSelectedFile().toPath()) : Optional.empty();
        }

        @Override
        public Optional<java.nio.file.Path> open(Component parent) {
            javax.swing.JFileChooser c = new javax.swing.JFileChooser();
            c.setDialogTitle(said.say("bookmark.restore.title"));
            return c.showOpenDialog(parent) == javax.swing.JFileChooser.APPROVE_OPTION
                    ? Optional.of(c.getSelectedFile().toPath()) : Optional.empty();
        }
    };

    /** Where the owner's choice about the integration is kept; none, and the menu does not offer it. */
    private juranometria.bookmark.integration.IntegrationStore integration;

    /** Offers Integration... in the library menu, kept in this store. */
    public void offerIntegration(juranometria.bookmark.integration.IntegrationStore store) {
        this.integration = store;
    }

    /** The clock that dates an export's suggested name. */
    java.time.Clock clock = java.time.Clock.systemUTC();

    private void showLibraryMenu() {
        javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
        javax.swing.JMenuItem export = new javax.swing.JMenuItem(said.say("bookmark.export.label"));
        export.getAccessibleContext().setAccessibleName(said.say("bookmark.export.a11y"));
        Explain.selfExplanatory(export, said.say("bookmark.export.explain"));
        export.addActionListener(e -> exportLibrary());
        javax.swing.JMenuItem restore = new javax.swing.JMenuItem(said.say("bookmark.restore.label"));
        restore.getAccessibleContext().setAccessibleName(said.say("bookmark.restore.a11y"));
        Explain.selfExplanatory(restore, said.say("bookmark.restore.explain"));
        restore.addActionListener(e -> restoreFromFile());
        menu.add(export);
        menu.add(restore);
        if (integration != null) {
            javax.swing.JMenuItem integrate = new javax.swing.JMenuItem(
                    said.say("bookmark.integration.label"));
            integrate.getAccessibleContext().setAccessibleName(said.say("bookmark.integration.a11y"));
            Explain.selfExplanatory(integrate, said.say("bookmark.integration.explain"));
            integrate.addActionListener(e -> IntegrationDialog.open(
                    SwingUtilities.getWindowAncestor(this), said, integration));
            menu.addSeparator();
            menu.add(integrate);
        }
        menu.show(libraryMenu, 0, libraryMenu.getHeight());
    }

    /** Exports the whole library to a chosen file; asks before replacing one. */
    void exportLibrary() {
        if (!(library.state() instanceof LibraryState.Available a)) {
            return;
        }
        String suggested = said.say("bookmark.export.name",
                java.time.LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC).toString());
        Optional<java.nio.file.Path> to = chooser.save(this, suggested);
        if (to.isEmpty()) {
            return;
        }
        if (java.nio.file.Files.exists(to.get())) {
            Object[] options = {said.say("bookmark.export.replace"), said.say("bookmark.add.cancel.label")};
            if (asker.ask(this, said.say("bookmark.export.exists", to.get().getFileName()),
                    said.say("bookmark.export.title"), options) != 0) {
                return;
            }
        }
        try {
            library.exportTo(to.get());
            say(said.say("bookmark.export.done", a.library().bookmarks().size(),
                    a.library().folders().size(), to.get().getFileName()));
        } catch (java.io.IOException | RuntimeException refused) {
            say(said.say("bookmark.export.failed", refused.getMessage()));
        }
    }

    /** Restores the library from a chosen file, after a summary and the reader's yes. */
    void restoreFromFile() {
        Optional<java.nio.file.Path> from = chooser.open(this);
        if (from.isEmpty()) {
            return;
        }
        try {
            BookmarkLibrary.RestoreSummary summary = library.inspect(from.get());
            if (summary instanceof BookmarkLibrary.RestoreSummary.Refused refused) {
                say(said.say("bookmark.restore.refused", from.get().getFileName(), refused.reason()));
                return;
            }
            BookmarkLibrary.RestoreSummary.Restorable r = (BookmarkLibrary.RestoreSummary.Restorable) summary;
            String question = said.say("bookmark.restore.question", from.get().getFileName(),
                    r.bookmarks(), r.folders(), r.needingAttention(),
                    r.writtenBy().isBlank() ? "?" : r.writtenBy());
            Object[] options = {said.say("bookmark.restore.replace"), said.say("bookmark.add.cancel.label")};
            if (asker.ask(this, question, said.say("bookmark.restore.title"), options) != 0) {
                return;
            }
            java.nio.file.Path kept = library.restoreFrom(from.get());
            say(said.say("bookmark.restore.done", r.bookmarks(), kept.getFileName()));
        } catch (java.io.IOException | RuntimeException refused) {
            say(said.say("bookmark.restore.failed", refused.getMessage()));
        }
    }

    private void recover(LibraryState.BackupOffer offer) {
        Object[] options = {said.say("bookmark.recover.yes"), said.say("bookmark.add.cancel.label")};
        if (asker.ask(this, said.say("bookmark.recover.question", offer.bookmarks(), offer.folders(),
                WHEN.format(offer.written())), said.say("bookmark.recover.title"), options) != 0) {
            return;
        }
        try {
            library.recoverFromBackup(offer);
            say(said.say("bookmark.recover.done"));
        } catch (java.io.IOException | RuntimeException refused) {
            say(said.say("bookmark.restore.failed", refused.getMessage()));
        }
    }

    private static void fill(DefaultMutableTreeNode parent, List<Node> nodes) {
        for (Node n : nodes) {
            boolean holds = n instanceof Node.Folder || n instanceof Node.Bookmark b && !b.objects().isEmpty();
            DefaultMutableTreeNode child = new DefaultMutableTreeNode(n, holds);
            parent.add(child);
            if (n instanceof Node.Folder f) {
                fill(child, f.children());
            } else if (n instanceof Node.Bookmark b) {
                // An observation opens like a folder onto the objects bookmarked in it (#765).
                for (ObservedObject o : b.objects()) {
                    child.add(new DefaultMutableTreeNode(new Library.Held(b, o), false));
                }
            }
        }
    }

    private Set<String> expandedIds() {
        Set<String> out = new HashSet<>();
        for (int row = 0; row < tree.getRowCount(); row++) {
            TreePath path = tree.getPathForRow(row);
            Object node = ((DefaultMutableTreeNode) path.getLastPathComponent()).getUserObject();
            if (node instanceof Node n && !(node instanceof Node.Kept) && tree.isExpanded(path)) {
                out.add(n.id());
            }
        }
        return out;
    }

    /** Chooses an entry, for photographs and studies. */
    public void selectForStudy(String id) {
        select(id);
    }

    /** Chooses the entry with this id, opening the folders above it. */
    void select(String id) {
        DefaultMutableTreeNode root = (DefaultMutableTreeNode) tree.getModel().getRoot();
        java.util.Enumeration<javax.swing.tree.TreeNode> all = root.depthFirstEnumeration();
        while (all.hasMoreElements()) {
            DefaultMutableTreeNode n = (DefaultMutableTreeNode) all.nextElement();
            if (n.getUserObject() instanceof Node node && node.id().equals(id)
                    || n.getUserObject() instanceof Library.Held held && held.object().id().equals(id)) {
                TreePath path = new TreePath(n.getPath());
                tree.expandPath(path.getParentPath());
                tree.setSelectionPath(path);
                tree.scrollPathToVisible(path);
                return;
            }
        }
    }

    /** The chosen entry; empty for the root or nothing. */
    Optional<Node> chosen() {
        TreePath path = tree.getSelectionPath();
        if (path == null) {
            return Optional.empty();
        }
        Object node = ((DefaultMutableTreeNode) path.getLastPathComponent()).getUserObject();
        return node instanceof Node n ? Optional.of(n) : Optional.empty();
    }

    /** The chosen object inside an observation; empty for anything else. */
    Optional<Library.Held> chosenObject() {
        TreePath path = tree.getSelectionPath();
        if (path == null) {
            return Optional.empty();
        }
        Object node = ((DefaultMutableTreeNode) path.getLastPathComponent()).getUserObject();
        return node instanceof Library.Held h ? Optional.of(h) : Optional.empty();
    }

    private void chosenChanged() {
        Optional<Node> chosen = chosen();
        Optional<Library.Held> object = chosenObject();
        boolean available = library.state() instanceof LibraryState.Available;
        open.setEnabled(available && (chosen.orElse(null) instanceof Node.Bookmark || object.isPresent()));
        edit.setEnabled(available && (chosen.orElse(null) instanceof Node.Bookmark
                || chosen.orElse(null) instanceof Node.Folder || object.isPresent()));
        delete.setEnabled(available && (chosen.isPresent() || object.isPresent()));
        newFolder.setEnabled(available);
        libraryMenu.setEnabled(available);
        table.setEnabled(available && tableFolder().isPresent());
        up.setEnabled(available && (chosen.isPresent() || object.isPresent()));
        down.setEnabled(available && (chosen.isPresent() || object.isPresent()));
        // An object is added to an observation: a bookmark with an observation time and a place (S-1).
        boolean observation = chosen.orElse(null) instanceof Node.Bookmark b && b.canHoldObjects();
        addObject.setEnabled(available && observation);
        String why = observation ? "bookmark.object.add" : "bookmark.object.add.needs";
        Explain.dynamic(addObject, said.say(why + ".hover"), said.say(why + ".explain"));
        details.setText(object.map(this::describe)
                .or(() -> chosen.map(this::describe)).orElse(said.say("bookmark.details.none")));
        details.setCaretPosition(0);
        showLinks(object.map(this::linksOf).orElseGet(() -> chosen.orElse(null) instanceof Node.Bookmark b
                ? linksOf(b.values(), parentOf(b.id())) : List.of()));
    }

    /** How a link is opened: the system's browser, or a test's record. */
    Links links = Links.system();

    /** The folder a table would open for: the chosen folder, or the library itself when its root is chosen. */
    Optional<String> tableFolder() {
        TreePath path = tree.getSelectionPath();
        if (path == null) {
            return Optional.empty();
        }
        if (path.getPathCount() == 1) {
            return Optional.of(BookmarkLibrary.ROOT);
        }
        return chosen().filter(Node.Folder.class::isInstance).map(Node::id);
    }

    /** The table's view of this tab: the same details, links and Open. */
    FolderTable.Source tableSource() {
        return new FolderTable.Source() {
            @Override
            public String describe(FolderRows.Row row) {
                return row.held().map(BookmarksPanel.this::describe)
                        .orElseGet(() -> BookmarksPanel.this.describe(row.bookmark()));
            }

            @Override
            public List<FolderTable.Link> links(FolderRows.Row row) {
                return row.held().map(BookmarksPanel.this::linksOf)
                        .orElseGet(() -> linksOf(row.bookmark().values(), row.folderId())).stream()
                        .map(e -> new FolderTable.Link(e.named(), e.value())).toList();
            }

            @Override
            public String open(FolderRows.Row row) {
                // An object's row holds it as it opens: the observation's time and place, its own view (S-8).
                return reportWords(host.open(row.bookmark()));
            }
        };
    }

    /** What a reader arranged in a folder's table this session. */
    FolderTable.Settings tableSettings(String folderId) {
        return tableSettings.computeIfAbsent(folderId, id -> new FolderTable.Settings());
    }

    /** A folder's table with a row chosen, for photographs and studies; it follows the library until the process ends. */
    public JComponent tableForStudy(String folderId, String chosenId) {
        FolderTable.Content content = new FolderTable.Content(said, library, folderId, tableSource(), nameOf,
                links, new FolderTable.Settings());
        FolderTable.headingsWithoutWindow(content);
        if (chosenId != null) {
            content.select(chosenId);
        }
        return content;
    }

    /** A folder's table with Show objects ticked and a row chosen, for photographs and studies. */
    public JComponent tableWithObjectsForStudy(String folderId, String chosenId) {
        FolderTable.Settings settings = new FolderTable.Settings();
        settings.objects = true;
        FolderTable.Content content = new FolderTable.Content(said, library, folderId, tableSource(), nameOf,
                links, settings);
        FolderTable.headingsWithoutWindow(content);
        if (chosenId != null) {
            content.select(chosenId);
        }
        return content;
    }

    /** The folder editor's content, for photographs and studies. */
    public static JComponent folderEditorForStudy(InterfaceText said, BookmarkLibrary library, Node.Folder folder) {
        return new FolderDialog.Content(said, library, folder);
    }

    private void showTable() {
        tableFolder().ifPresent(folderId -> FolderTable.open(SwingUtilities.getWindowAncestor(this), said,
                library, folderId, tableSource(), nameOf, links, tableSettings(folderId)));
    }

    /** The links among these values that can be opened. */
    private List<Entered> linksOf(List<juranometria.bookmark.FieldValue> values, String folderId) {
        return entered(values, folderId).stream()
                .filter(e -> e.link() && Links.address(e.value()).isPresent()).toList();
    }

    /** An object's links: its own, and its observation's where it has none (S-4). */
    private List<Entered> linksOf(Library.Held held) {
        return linksOf(held.object().shown(held.observation()), parentOf(held.observation().id()));
    }

    private void showLinks(List<Entered> shown) {
        linkRow.removeAll();
        for (Entered e : shown) {
            JButton open = new JButton(said.say("bookmark.fields.openNamed.label", e.named()));
            open.getAccessibleContext().setAccessibleName(said.say("bookmark.fields.open.a11y", e.named()));
            FieldsSection.offer(said, links, open, e.value());
            open.addActionListener(pressed -> links.open(Links.address(e.value()).orElseThrow(), taken -> {
                if (!taken) {
                    say(said.say("bookmark.fields.open.failed"));
                }
            }));
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
            row.add(open);
            linkRow.add(row);
        }
        linkRow.setVisible(linkRow.getComponentCount() > 0);
        linkRow.revalidate();
        linkRow.repaint();
    }

    /** One text held for a field: the field, its name as shown, and whether it is a link. */
    private record Entered(String fieldId, String named, String value, boolean link) {
    }

    /** The bookmark's texts: its folders' fields in their order, then what it keeps besides. */
    private List<Entered> entered(Node.Bookmark b) {
        return entered(b.values(), parentOf(b.id()));
    }

    /** These texts as a bookmark in this folder shows them. */
    private List<Entered> entered(List<juranometria.bookmark.FieldValue> values, String folderId) {
        if (values.isEmpty() || !(library.state() instanceof LibraryState.Available a)) {
            return List.of();
        }
        List<Entered> out = new ArrayList<>();
        java.util.Map<String, juranometria.bookmark.FieldValue> left = new java.util.LinkedHashMap<>();
        values.forEach(v -> left.put(v.fieldId(), v));
        for (FolderFields.InReach f : FolderFields.in(a.library(), folderId, said.say("bookmark.root"))) {
            juranometria.bookmark.FieldValue v = left.remove(f.field().id());
            if (v != null) {
                out.add(new Entered(v.fieldId(), f.named(), v.value(), f.field().isLink()));
            }
        }
        for (juranometria.bookmark.FieldValue v : left.values()) {
            Optional<juranometria.bookmark.FieldValue.Last> last = FolderFields.label(a.library(), v);
            out.add(new Entered(v.fieldId(), said.say("bookmark.details.kept.field",
                    FolderFields.keptName(a.library(), v, left.values(),
                            said.say("bookmark.fields.unnamed"))), v.value(),
                    last.filter(l -> l.type().equals(juranometria.bookmark.FieldDefinition.LINK)).isPresent()));
        }
        return out;
    }

    /** The details of an entry, in the interface's words. */
    String describe(Node node) {
        return switch (node) {
            case Node.Folder f -> said.say("bookmark.details.folder", f.title(), f.children().size())
                    + (f.fields().isEmpty() ? "" : "\n" + said.say("bookmark.details.fields",
                            String.join(", ", f.fields().stream()
                                    .map(juranometria.bookmark.FieldDefinition::name).toList())));
            case Node.Kept k -> said.say("bookmark.details.kept", String.join("; ", k.reasons()));
            case Node.Bookmark b -> {
                List<String> lines = new ArrayList<>();
                lines.add(b.title());
                lines.add(b.view().wholeSky()
                        ? said.say("bookmark.view.wholeSky")
                        : said.say("bookmark.details.view",
                                juranometria.chart.SkyFormat.formatRa(b.view().raDegrees()) + ", "
                                        + juranometria.chart.SkyFormat.formatDec(b.view().decDegrees()),
                                field(b.view().fieldWidthDegrees())));
                if (!b.subjects().isEmpty()) {
                    List<String> names = new ArrayList<>();
                    for (Subject s : b.subjects()) {
                        names.add((b.primary().filter(s::equals).isPresent() ? "★ " : "") + nameOf.apply(s));
                    }
                    lines.add(said.say("bookmark.details.subjects", String.join(", ", names)));
                }
                b.time().ifPresent(t -> lines.add(said.say(t.purpose() == ChartTime.Purpose.EVENT
                        ? "bookmark.details.event" : "bookmark.details.observation", WHEN.format(t.instant()))));
                b.place().ifPresent(p -> lines.add(said.say("bookmark.details.place",
                        String.format(Locale.ROOT, "%.3f°", p.latitudeDegrees()),
                        String.format(Locale.ROOT, "%.3f°", p.eastLongitudeDegrees()))));
                if (!b.objects().isEmpty()) {
                    lines.add(said.say("bookmark.details.objects", b.objects().size()));
                }
                entered(b).forEach(e -> lines.add(e.named() + ": " + e.value()));
                b.note().ifPresent(lines::add);
                yield String.join("\n", lines);
            }
        };
    }

    /**
     * The details of an object inside an observation: every line it takes
     * from the observation - the time, the place, and each field it has no
     * text of its own for - says so.
     */
    String describe(Library.Held held) {
        ObservedObject o = held.object();
        Node.Bookmark in = held.observation();
        List<String> lines = new ArrayList<>();
        lines.add(o.title());
        lines.add(said.say("bookmark.details.object.in", in.title()));
        lines.add(o.target().map(t -> said.say("bookmark.details.object.target", nameOf.apply(t)))
                .orElse(said.say("bookmark.details.object.noTarget")));
        lines.add(o.view().wholeSky()
                ? said.say("bookmark.view.wholeSky")
                : said.say("bookmark.details.view",
                        juranometria.chart.SkyFormat.formatRa(o.view().raDegrees()) + ", "
                                + juranometria.chart.SkyFormat.formatDec(o.view().decDegrees()),
                        field(o.view().fieldWidthDegrees())));
        in.time().ifPresent(t -> lines.add(said.say("bookmark.details.object.time", WHEN.format(t.instant()))));
        in.place().ifPresent(p -> lines.add(said.say("bookmark.details.object.place",
                String.format(Locale.ROOT, "%.3f°", p.latitudeDegrees()),
                String.format(Locale.ROOT, "%.3f°", p.eastLongitudeDegrees()))));
        for (Entered e : entered(o.shown(in), parentOf(in.id()))) {
            lines.add(o.takes(e.fieldId()) ? said.say("bookmark.details.object.taken", e.named(), e.value())
                    : e.named() + ": " + e.value());
        }
        o.note().ifPresent(lines::add);
        return String.join("\n", lines);
    }

    private static String field(double degrees) {
        return (degrees == Math.rint(degrees) ? Long.toString((long) degrees) : Double.toString(degrees)) + "°";
    }

    /** Opens the chosen bookmark and says what became of its subjects. */
    void openChosen() {
        Optional<Library.Held> object = chosenObject();
        if (object.isPresent()) {
            // The observation's time and place, the object's own view, its target selected (S-8).
            say(reportWords(host.open(object.get().object().opening(object.get().observation()))));
            return;
        }
        if (!(chosen().orElse(null) instanceof Node.Bookmark b)) {
            return;
        }
        BookmarkOpener.Report report = host.open(b);
        say(reportWords(report));
    }

    /** Adds an object inside the chosen observation, from the chart as it stands. */
    void addObject() {
        if (!(chosen().orElse(null) instanceof Node.Bookmark b) || !b.canHoldObjects()) {
            return;
        }
        ObjectDialog.add(SwingUtilities.getWindowAncestor(this), said, library, b, parentOf(b.id()),
                host.now(), nameOf).ifPresent(this::select);
    }

    /** The open report, in the interface's words. */
    String reportWords(BookmarkOpener.Report report) {
        List<String> parts = new ArrayList<>();
        parts.add(said.say(report.selected() ? "bookmark.opened.selected" : "bookmark.opened"));
        if (report.closerRefused()) {
            parts.add(said.say("bookmark.opened.closer"));
        }
        for (BookmarkOpener.SubjectReport s : report.subjects()) {
            if (s.outcome() != BookmarkOpener.Outcome.DRAWN) {
                parts.add(said.say("bookmark.outcome." + s.outcome().name().toLowerCase(Locale.ROOT),
                        nameOf.apply(s.subject())));
            }
        }
        return String.join(" ", parts);
    }

    private void say(String sentence) {
        message.setText("<html>" + sentence.replace("&", "&amp;").replace("<", "&lt;") + "</html>");
        message.getAccessibleContext().setAccessibleName(sentence);
    }

    private void editChosen() {
        Optional<Node> chosen = chosen();
        Window owner = SwingUtilities.getWindowAncestor(this);
        Optional<Library.Held> object = chosenObject();
        if (object.isPresent()) {
            String id = object.get().object().id();
            ObjectDialog.edit(owner, said, library, object.get(), parentOf(object.get().observation().id()),
                    host.now(), nameOf);
            select(id);
            return;
        }
        if (chosen.orElse(null) instanceof Node.Bookmark b) {
            BookmarkCapture.Proposal now = host.now();
            AddBookmarkDialog.edit(owner, said, library,
                    new AddBookmarkDialog.Editing(b, parentOf(b.id()), now.view(), now), nameOf);
            select(b.id());
        } else if (chosen.orElse(null) instanceof Node.Folder f) {
            FolderDialog.open(owner, said, library, f);
            select(f.id());
        }
    }

    private void newFolder() {
        String title = JOptionPane.showInputDialog(this, said.say("bookmark.folder.name.label"),
                said.say("bookmark.newFolder.title"), JOptionPane.PLAIN_MESSAGE);
        if (title == null || title.isBlank()) {
            return;
        }
        Optional<Node> chosen = chosen();
        String parent = chosen.orElse(null) instanceof Node.Folder f ? f.id()
                : chosen.map(n -> parentOf(n.id()))
                        .or(() -> chosenObject().map(h -> parentOf(h.observation().id())))
                        .orElse(BookmarkLibrary.ROOT);
        try {
            String id = library.addFolder(parent, Integer.MAX_VALUE, title.strip());
            SwingUtilities.invokeLater(() -> select(id));
        } catch (IOException | IllegalArgumentException | IllegalStateException refused) {
            say(said.say("bookmark.refused.notsaved", refused.getMessage()));
        }
    }

    /** Deletes the chosen entry after asking; a folder's contents are kept unless deletion is chosen. */
    void deleteChosen() {
        Optional<Node> chosen = chosen();
        Optional<Library.Held> object = chosenObject();
        if (object.isPresent()) {
            Object[] options = {said.say("bookmark.delete.confirm"), said.say("bookmark.add.cancel.label")};
            try {
                if (asker.ask(this, said.say("bookmark.delete.object.question", object.get().object().title(),
                        object.get().observation().title()), said.say("bookmark.delete.title"), options) == 0) {
                    library.removeObject(object.get().object().id());
                }
            } catch (IOException | IllegalArgumentException | IllegalStateException refused) {
                say(said.say("bookmark.refused.notsaved", refused.getMessage()));
            }
            return;
        }
        if (chosen.isEmpty()) {
            return;
        }
        try {
            if (chosen.get() instanceof Node.Bookmark b && !b.objects().isEmpty()) {
                // The objects go with their observation (S-7): said, with the count, before anything is deleted.
                Object[] options = {said.say("bookmark.delete.observation.confirm"),
                        said.say("bookmark.add.cancel.label")};
                if (asker.ask(this, said.say("bookmark.delete.observation.question", b.title(),
                        b.objects().size()), said.say("bookmark.delete.title"), options) == 0) {
                    library.remove(b.id());
                }
            } else if (chosen.get() instanceof Node.Folder f) {
                Object[] options = {said.say("bookmark.delete.folder.keep"),
                        said.say("bookmark.delete.folder.all"), said.say("bookmark.add.cancel.label")};
                Library inside = new Library("", f.children());
                int answer = asker.ask(this, said.say("bookmark.delete.folder.question", f.title(),
                        inside.bookmarks().size(), inside.folders().size(), inside.kept().size()),
                        said.say("bookmark.delete.title"), options);
                if (answer == 0) {
                    library.removeFolder(f.id(), BookmarkLibrary.Contents.KEEP);
                } else if (answer == 1) {
                    library.removeFolder(f.id(), BookmarkLibrary.Contents.DELETE);
                }
            } else {
                String what = chosen.get() instanceof Node.Bookmark b ? b.title() : said.say("bookmark.kept.name");
                Object[] options = {said.say("bookmark.delete.confirm"), said.say("bookmark.add.cancel.label")};
                int answer = asker.ask(this, said.say("bookmark.delete.question", what),
                        said.say("bookmark.delete.title"), options);
                if (answer == 0) {
                    library.remove(chosen.get().id());
                }
            }
        } catch (IOException | IllegalArgumentException | IllegalStateException refused) {
            say(said.say("bookmark.refused.notsaved", refused.getMessage()));
        }
    }

    /** How a question is asked: the option pane, or a test's answer. */
    interface Asker {
        int ask(Component parent, String question, String title, Object[] options);
    }

    Asker asker = (parent, question, title, options) -> JOptionPane.showOptionDialog(parent, question, title,
            JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[0]);

    /** Moves the chosen entry within its folder; package-visible for tests. */
    void shift(int by) {
        Optional<Node> chosen = chosen();
        Optional<Library.Held> object = chosenObject();
        if (object.isPresent()) {
            // An object moves among the objects of its own observation, and nowhere else (S-7).
            String id = object.get().object().id();
            List<ObservedObject> all = object.get().observation().objects();
            int to = all.indexOf(object.get().object()) + by;
            if (to < 0 || to >= all.size()) {
                return;
            }
            try {
                library.moveObject(id, to);
                SwingUtilities.invokeLater(() -> select(id));
            } catch (IOException | IllegalArgumentException | IllegalStateException refused) {
                say(said.say("bookmark.refused.notsaved", refused.getMessage()));
            }
            return;
        }
        if (chosen.isEmpty() || !(library.state() instanceof LibraryState.Available a)) {
            return;
        }
        String id = chosen.get().id();
        String parent = parentOf(id);
        List<Node> siblings = parent.equals(BookmarkLibrary.ROOT) ? a.library().root()
                : ((Node.Folder) a.library().find(parent).orElseThrow()).children();
        int at = -1;
        for (int i = 0; i < siblings.size(); i++) {
            if (siblings.get(i).id().equals(id)) {
                at = i;
            }
        }
        int to = at + by;
        if (at < 0 || to < 0 || to >= siblings.size()) {
            return;
        }
        try {
            library.move(id, parent, to);
            SwingUtilities.invokeLater(() -> select(id));
        } catch (IOException | IllegalArgumentException | IllegalStateException refused) {
            say(said.say("bookmark.refused.notsaved", refused.getMessage()));
        }
    }

    /** The id of the folder holding an entry; the root's for a top-level one. */
    String parentOf(String id) {
        if (!(library.state() instanceof LibraryState.Available a)) {
            return BookmarkLibrary.ROOT;
        }
        return parentIn(a.library().root(), BookmarkLibrary.ROOT, id).orElse(BookmarkLibrary.ROOT);
    }

    private static Optional<String> parentIn(List<Node> nodes, String parent, String id) {
        for (Node n : nodes) {
            if (n.id().equals(id)) {
                return Optional.of(parent);
            }
            if (n instanceof Node.Folder f) {
                Optional<String> inner = parentIn(f.children(), f.id(), id);
                if (inner.isPresent()) {
                    return inner;
                }
            }
        }
        return Optional.empty();
    }

    /** The tree's rows: a title, ◷ for a timed bookmark, ⚠ and words for a record needing attention. */
    private final class Renderer extends DefaultTreeCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTreeCellRendererComponent(JTree t, Object value, boolean selected,
                                                      boolean expanded, boolean leaf, int row,
                                                      boolean focused) {
            Object node = ((DefaultMutableTreeNode) value).getUserObject();
            String shown = switch (node) {
                case Node.Folder f -> f.title();
                case Node.Bookmark b -> b.title() + (b.time().isPresent() ? "  ◷" : "");
                case Node.Kept k -> "⚠ " + said.say("bookmark.kept.name") + " - " + said.say("bookmark.kept.attention");
                case Library.Held h -> h.object().title();
                default -> String.valueOf(node);
            };
            Component c = super.getTreeCellRendererComponent(t, shown, selected, expanded,
                    node instanceof Node.Bookmark || node instanceof Node.Kept || node instanceof Library.Held,
                    row, focused);
            if (node instanceof Node.Folder || !(node instanceof Node)) {
                setIcon(expanded ? getOpenIcon() : getClosedIcon());
            }
            return c;
        }
    }
}
