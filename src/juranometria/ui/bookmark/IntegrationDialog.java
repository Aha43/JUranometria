package juranometria.ui.bookmark;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.UIManager;
import javax.swing.WindowConstants;

import juranometria.bookmark.integration.IntegrationState;
import juranometria.bookmark.integration.IntegrationStore;
import juranometria.ui.Explain;
import juranometria.ui.language.InterfaceText;

/**
 * Bookmarks, Library, Integration... (#783 rulings 2 and 3, built in
 * #781): the owner's own switch for letting another program on this
 * computer use the bookmark library, off until turned on here, and how
 * much of the library such a program may read. The choice is kept beside
 * the library, where the adapter reads it at every call, with the
 * application open or closed. This is also where it is turned off.
 */
final class IntegrationDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private IntegrationDialog(Window owner, InterfaceText said, Content content) {
        super(owner, said.say("bookmark.integration.title"), ModalityType.APPLICATION_MODAL);
        getAccessibleContext().setAccessibleName(said.say("bookmark.integration.title"));
        getAccessibleContext().setAccessibleDescription(said.say("bookmark.integration.explain"));
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        content.done = this::dispose;
        setContentPane(content);
        getRootPane().registerKeyboardAction(event -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().setDefaultButton(content.save);
        pack();
        setLocationRelativeTo(owner);
    }

    static void open(Window owner, InterfaceText said, IntegrationStore store) {
        new IntegrationDialog(owner, said, new Content(said, store)).setVisible(true);
    }

    /** The dialog's content, constructible without a window for tests and photographs. */
    static final class Content extends JPanel {

        private static final long serialVersionUID = 1L;

        private final InterfaceText said;
        private final IntegrationStore store;
        final JCheckBox enabled;
        final JRadioButton task;
        final JRadioButton whole;
        final JLabel status = new JLabel(" ");
        final JButton save;
        Runnable done = () -> { };

        Content(InterfaceText said, IntegrationStore store) {
            super(new BorderLayout(0, 10));
            this.said = said;
            this.store = store;
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            IntegrationState now;
            String unreadable = null;
            try {
                now = store.read();
            } catch (IOException cannot) {
                // Never read as on: shown off, and saving writes a readable choice.
                now = IntegrationState.initial();
                unreadable = said.say("bookmark.integration.unreadable", cannot.getMessage());
            }

            JPanel form = new JPanel();
            form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
            enabled = new JCheckBox(said.say("bookmark.integration.enabled.label"), now.enabled());
            enabled.getAccessibleContext().setAccessibleName(said.say("bookmark.integration.enabled.a11y"));
            Explain.selfExplanatory(enabled, said.say("bookmark.integration.enabled.explain"));
            form.add(left(enabled));
            form.add(words("bookmark.integration.what"));
            form.add(Box.createVerticalStrut(8));

            form.add(left(new JLabel(said.say("bookmark.integration.reading.heading"))));
            task = new JRadioButton(said.say("bookmark.integration.reading.task.label"),
                    now.reading() == IntegrationState.Reading.TASK);
            task.getAccessibleContext().setAccessibleName(
                    said.say("bookmark.integration.reading.task.a11y"));
            Explain.selfExplanatory(task, said.say("bookmark.integration.reading.task.explain"));
            whole = new JRadioButton(said.say("bookmark.integration.reading.library.label"),
                    now.reading() == IntegrationState.Reading.LIBRARY);
            whole.getAccessibleContext().setAccessibleName(
                    said.say("bookmark.integration.reading.library.a11y"));
            Explain.selfExplanatory(whole, said.say("bookmark.integration.reading.library.explain"));
            ButtonGroup reading = new ButtonGroup();
            reading.add(task);
            reading.add(whole);
            form.add(left(task));
            form.add(left(whole));
            form.add(words("bookmark.integration.conversation"));
            form.add(Box.createVerticalStrut(8));
            form.add(words("bookmark.integration.older"));
            add(form, BorderLayout.CENTER);

            Runnable follow = () -> {
                task.setEnabled(enabled.isSelected());
                whole.setEnabled(enabled.isSelected());
            };
            enabled.addActionListener(e -> follow.run());
            follow.run();

            save = new JButton(said.say("bookmark.integration.save.label"));
            save.getAccessibleContext().setAccessibleName(said.say("bookmark.integration.save.a11y"));
            Explain.selfExplanatory(save, said.say("bookmark.integration.save.explain"));
            save.addActionListener(e -> save());
            JButton cancel = new JButton(said.say("bookmark.add.cancel.label"));
            cancel.getAccessibleContext().setAccessibleName(said.say("bookmark.add.cancel.a11y"));
            Explain.selfExplanatory(cancel, said.say("bookmark.integration.cancel.explain"));
            cancel.addActionListener(e -> done.run());
            JPanel foot = new JPanel(new BorderLayout(8, 0));
            foot.add(status, BorderLayout.CENTER);
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
            buttons.add(cancel);
            buttons.add(save);
            foot.add(buttons, BorderLayout.EAST);
            add(foot, BorderLayout.SOUTH);
            if (unreadable != null) {
                say(unreadable);
            }
        }

        private static JComponent left(JComponent component) {
            component.setAlignmentX(LEFT_ALIGNMENT);
            return component;
        }

        private JComponent words(String key) {
            JTextArea text = new JTextArea(said.say(key), 0, 52);
            text.setLineWrap(true);
            text.setWrapStyleWord(true);
            text.setEditable(false);
            text.setFocusable(false);
            text.setOpaque(false);
            text.setFont(UIManager.getFont("Label.font"));
            text.setBorder(BorderFactory.createEmptyBorder(2, 22, 2, 0));
            // A wrapping text knows its height only once it has a width.
            // Given its width here, it asks for all its lines, and the
            // dialog is packed tall enough to show them.
            text.setSize(text.getPreferredSize().width, Short.MAX_VALUE);
            java.awt.Dimension all = text.getPreferredSize();
            text.setPreferredSize(all);
            text.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, all.height));
            return left(text);
        }

        private void say(String words) {
            status.setText(words);
            status.getAccessibleContext().setAccessibleName(words);
        }

        /** Saves the choice, or says why not; package-visible for tests. */
        void save() {
            try {
                IntegrationState now;
                try {
                    now = store.read();
                } catch (IOException cannot) {
                    now = IntegrationState.initial();
                }
                store.write(now.withEnabled(enabled.isSelected()).withReading(whole.isSelected()
                        ? IntegrationState.Reading.LIBRARY : IntegrationState.Reading.TASK));
                done.run();
            } catch (IOException refused) {
                say(said.say("bookmark.integration.notsaved", refused.getMessage()));
            }
        }
    }
}
