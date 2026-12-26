package juranometria.ui.bookmark;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import juranometria.bookmark.FieldDefinition;
import juranometria.bookmark.FieldValue;
import juranometria.bookmark.Library;
import juranometria.ui.Explain;
import juranometria.ui.language.InterfaceText;

/**
 * The part of the bookmark editor a folder's fields take (#753): one row
 * per field in reach, under the name of the folder it comes from, and below
 * them the text the bookmark keeps for fields that folder does not have.
 * Not there at all when there is neither. Choosing another folder loses
 * nothing: what was typed stays, and moves to the kept rows if need be.
 */
final class FieldsSection extends JScrollPane {

    private static final long serialVersionUID = 1L;

    /** The tallest the section grows before it scrolls. */
    private static final int MOST = 216;
    private static final int LABEL_LEAST = 80;
    private static final int LABEL_MOST = 170;

    private final InterfaceText said;
    private final Links links;
    private final java.util.function.Consumer<String> say;
    private final JPanel rows = new JPanel(new GridBagLayout());
    /** The bookmark's texts by field, in their stored order; a blank one is absent. */
    private final Map<String, FieldValue> held = new LinkedHashMap<>();
    /** The rows that can be typed in now, by field. */
    final Map<String, JTextField> typed = new LinkedHashMap<>();
    /** What each of those rows showed at first. */
    private final Map<String, String> shown = new LinkedHashMap<>();
    /** The buttons of the kept rows and the links, by field. */
    final Map<String, JButton> removes = new LinkedHashMap<>();
    final Map<String, JButton> opens = new LinkedHashMap<>();
    /**
     * For an object inside an observation (#765, S-4): the observation's
     * text by field. An empty row shows it in grey and stores nothing.
     */
    private final Map<String, String> through;
    private Library library;
    private String folderId;
    private Runnable resized = () -> { };

    FieldsSection(InterfaceText said, Links links, java.util.function.Consumer<String> say,
                  List<FieldValue> values) {
        this(said, links, say, values, Map.of());
    }

    FieldsSection(InterfaceText said, Links links, java.util.function.Consumer<String> say,
                  List<FieldValue> values, Map<String, String> through) {
        super(VERTICAL_SCROLLBAR_AS_NEEDED, HORIZONTAL_SCROLLBAR_NEVER);
        this.said = said;
        this.links = links;
        this.say = say;
        this.through = Map.copyOf(through);
        setViewportView(rows);
        setBorder(BorderFactory.createEmptyBorder());
        getVerticalScrollBar().setUnitIncrement(16);
        values.forEach(v -> held.put(v.fieldId(), v));
        setVisible(false);
    }

    void whenResized(Runnable run) {
        resized = run;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension all = rows.getPreferredSize();
        boolean scrolls = all.height > MOST;
        return new Dimension(all.width + (scrolls ? getVerticalScrollBar().getPreferredSize().width : 0),
                Math.min(all.height, MOST));
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    /** Shows the fields of a folder, keeping every text typed so far. */
    void show(Library of, String folder) {
        collect();
        library = of;
        folderId = folder;
        build();
    }

    private void build() {
        rows.removeAll();
        typed.clear();
        shown.clear();
        removes.clear();
        opens.clear();
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        List<FolderFields.InReach> fields = FolderFields.in(library, folderId, said.say("bookmark.root"));
        Set<String> reach = new HashSet<>();
        String group = null;
        for (FolderFields.InReach f : fields) {
            if (!f.folderId().equals(group)) {
                heading(said.say("bookmark.fields.from", f.folder()), c);
                group = f.folderId();
            }
            reach.add(f.field().id());
            field(f, c);
        }
        List<FieldValue> kept = held.values().stream().filter(v -> !reach.contains(v.fieldId())).toList();
        if (!kept.isEmpty()) {
            heading(said.say("bookmark.fields.kept"), c);
            kept.forEach(v -> kept(v, kept, c));
        }
        setVisible(c.gridy > 0);
        rows.revalidate();
        rows.repaint();
        resized.run();
    }

    private void heading(String words, GridBagConstraints c) {
        JPanel line = new JPanel(new GridBagLayout());
        GridBagConstraints l = new GridBagConstraints();
        l.insets = new Insets(0, 0, 0, 6);
        line.add(new JLabel(words), l);
        l.gridx = 1;
        l.weightx = 1;
        l.fill = GridBagConstraints.HORIZONTAL;
        l.insets = new Insets(0, 0, 0, 0);
        line.add(new JSeparator(), l);
        c.gridx = 0;
        c.gridwidth = 3;
        c.weightx = 1;
        c.insets = new Insets(4, 0, 2, 0);
        rows.add(line, c);
        c.gridwidth = 1;
        c.gridy++;
    }

    private JTextField row(String name, String spoken, String value, JPanel ends, GridBagConstraints c) {
        return row(name, spoken, value, ends, c, null);
    }

    /** A text field that shows grey words while it is empty; they are no part of its text. */
    private static final class Shaded extends JTextField {

        private static final long serialVersionUID = 1L;

        private final String shade;

        Shaded(String value, int columns, String shade) {
            super(value, columns);
            this.shade = shade;
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(getDisabledTextColor());
                g2.setFont(getFont());
                java.awt.Insets in = getInsets();
                java.awt.FontMetrics fm = g2.getFontMetrics();
                g2.clipRect(in.left, in.top, getWidth() - in.left - in.right, getHeight() - in.top - in.bottom);
                g2.drawString(shade, in.left, in.top + (getHeight() - in.top - in.bottom - fm.getHeight()) / 2
                        + fm.getAscent());
                g2.dispose();
            }
        }
    }

    private JTextField row(String name, String spoken, String value, JPanel ends, GridBagConstraints c,
                           String shade) {
        JLabel label = new JLabel(name);
        Dimension wanted = label.getPreferredSize();
        if (wanted.width > LABEL_MOST) {
            label.setToolTipText(name);
        }
        Dimension fits = new Dimension(Math.max(LABEL_LEAST, Math.min(LABEL_MOST, wanted.width)), wanted.height);
        label.setPreferredSize(fits);
        label.setMinimumSize(fits);
        c.gridx = 0;
        c.weightx = 0;
        c.insets = new Insets(2, 0, 2, 6);
        rows.add(label, c);
        JTextField text = shade == null ? new JTextField(value, 14) : new Shaded(value, 14, shade);
        text.setCaretPosition(0);
        text.getAccessibleContext().setAccessibleName(spoken);
        label.setLabelFor(text);
        text.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                text.scrollRectToVisible(new java.awt.Rectangle(0, 0, text.getWidth(), text.getHeight()));
            }
        });
        c.gridx = 1;
        c.weightx = 1;
        c.gridwidth = ends == null ? 2 : 1;
        c.insets = new Insets(2, 0, 2, 0);
        rows.add(text, c);
        c.gridwidth = 1;
        if (ends != null) {
            c.gridx = 2;
            c.weightx = 0;
            rows.add(ends, c);
        }
        c.gridy++;
        return text;
    }

    private void field(FolderFields.InReach f, GridBagConstraints c) {
        FieldDefinition d = f.field();
        String value = Optional.ofNullable(held.get(d.id())).map(FieldValue::value).orElse("");
        JButton open = d.isLink() ? openButton(d.id(), f.named()) : null;
        String taken = through.get(d.id());
        JTextField text = row(d.name(), f.named(), value, open == null ? null : ends(open), c, taken);
        if (taken != null) {
            Explain.control(text, said.say("bookmark.object.field.hover"),
                    said.say("bookmark.object.field.explain", taken));
        } else {
            Explain.control(text, said.say(d.isLink() ? "bookmark.fields.link.hover" : "bookmark.fields.text.hover"),
                    said.say(d.isLink() ? "bookmark.fields.link.explain" : "bookmark.fields.text.explain",
                            f.folder()));
        }
        typed.put(d.id(), text);
        shown.put(d.id(), text.getText());
        if (open != null) {
            offer(open, text);
        }
    }

    private void kept(FieldValue v, List<FieldValue> all, GridBagConstraints c) {
        Optional<FieldValue.Last> last = FolderFields.label(library, v);
        String name = FolderFields.keptName(library, v, all, said.say("bookmark.fields.unnamed"));
        JButton open = last.filter(l -> l.type().equals(FieldDefinition.LINK)).isPresent()
                ? openButton(v.fieldId(), name) : null;
        JButton remove = new JButton(said.say("bookmark.add.remove.label"));
        remove.getAccessibleContext().setAccessibleName(said.say("bookmark.fields.kept.remove.a11y", name));
        Explain.control(remove, said.say("bookmark.fields.kept.remove.hover"),
                said.say("bookmark.fields.kept.remove.explain"));
        remove.addActionListener(e -> {
            collect();
            held.remove(v.fieldId());
            build();
        });
        removes.put(v.fieldId(), remove);
        JTextField text = row(name, said.say("bookmark.fields.kept.a11y", name), v.value(),
                open == null ? ends(remove) : ends(open, remove), c);
        text.setEditable(false);
        Explain.control(text, said.say("bookmark.fields.kept.hover"), said.say("bookmark.fields.kept.explain"));
        if (open != null) {
            offer(open, text);
        }
    }

    private static JPanel ends(JButton... buttons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.TRAILING, 6, 0));
        for (JButton b : buttons) {
            p.add(b);
        }
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, -6));
        return p;
    }

    private JButton openButton(String fieldId, String name) {
        JButton open = new JButton(said.say("bookmark.fields.open.label"));
        open.getAccessibleContext().setAccessibleName(said.say("bookmark.fields.open.a11y", name));
        opens.put(fieldId, open);
        return open;
    }

    /** Offers the link while its text is an address that can be opened, and says why not otherwise. */
    private void offer(JButton open, JTextField text) {
        Runnable follow = () -> offer(said, links, open, text.getText());
        text.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                follow.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                follow.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                follow.run();
            }
        });
        follow.run();
        open.addActionListener(e -> Links.address(text.getText()).ifPresent(address ->
                links.open(address, taken -> {
                    if (!taken) {
                        say.accept(said.say("bookmark.fields.open.failed"));
                    }
                })));
    }

    /** Enables a link's button, or disables it with the reason as its explanation. */
    static void offer(InterfaceText said, Links links, JButton open, String value) {
        boolean address = Links.address(value).isPresent();
        boolean can = links.available();
        open.setEnabled(address && can);
        String why = !can ? "bookmark.fields.open.unavailable"
                : address ? "bookmark.fields.open" : "bookmark.fields.open.notAddress";
        Explain.dynamic(open, said.say(why + ".hover"), said.say(why + ".explain"));
    }

    /** Takes what the rows hold now; a row nobody changed keeps its text exactly as stored. */
    private void collect() {
        typed.forEach((id, field) -> {
            String now = field.getText();
            if (now.equals(shown.get(id))) {
                return;
            }
            if (now.isBlank()) {
                held.remove(id);
            } else {
                held.put(id, new FieldValue(id, now.strip()));
            }
            shown.put(id, now);
        });
    }

    /** The values the bookmark would be saved with now. */
    List<FieldValue> values() {
        collect();
        return new ArrayList<>(held.values());
    }
}
