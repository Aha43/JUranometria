package juranometria.ui.bookmark;

import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.swing.JOptionPane;

import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.Library;
import juranometria.bookmark.LibraryState;
import juranometria.bookmark.Node;
import juranometria.bookmark.ObservedObject;
import juranometria.ui.language.InterfaceText;

/**
 * What a dialog says when the entry it is editing was changed after it
 * was opened (#783 ruling 7, built in #781): by another window, or by a
 * program using the integration. Nothing has been saved and the draft is
 * untouched. The reader may look at the entry as it now is, replace it
 * with the draft knowingly, or go back to the draft.
 */
final class StaleEditNotice {

    /** What the reader chose. */
    enum Choice { SAVE_MINE, BACK_TO_DRAFT }

    /** How the question is asked: option panes, or a test's answers. */
    interface Asker {
        int ask(Component parent, String message, String title, Object[] options);
    }

    static final Asker PANES = (parent, message, title, options) -> JOptionPane.showOptionDialog(parent,
            message, title, JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options,
            options[options.length - 1]);

    /** Replaced by tests; the option pane otherwise. */
    static Asker asker = PANES;

    private StaleEditNotice() {
    }

    static Choice ask(Component parent, InterfaceText said, BookmarkLibrary library, String id) {
        Object[] options = {said.say("bookmark.stale.show"), said.say("bookmark.stale.mine"),
                said.say("bookmark.stale.back")};
        while (true) {
            int chosen = asker.ask(parent, said.say("bookmark.stale.question"),
                    said.say("bookmark.stale.title"), options);
            if (chosen == 0) {
                asker.ask(parent, current(said, library, id), said.say("bookmark.stale.current.title"),
                        new Object[] {said.say("bookmark.stale.current.close")});
            } else {
                return chosen == 1 ? Choice.SAVE_MINE : Choice.BACK_TO_DRAFT;
            }
        }
    }

    /** The entry as the library now has it, in words. */
    static String current(InterfaceText said, BookmarkLibrary library, String id) {
        if (!(library.state() instanceof LibraryState.Available a)) {
            return said.say("bookmark.stale.current.gone");
        }
        Library now = a.library();
        List<String> lines = new ArrayList<>();
        Optional<Library.Held> held = now.object(id);
        Optional<Node> node = now.find(id);
        if (held.isPresent()) {
            ObservedObject o = held.get().object();
            lines.add(said.say("bookmark.stale.current.titled", o.title()));
            lines.add(said.say("bookmark.stale.current.in", held.get().observation().title()));
            o.note().ifPresent(n -> lines.add(said.say("bookmark.stale.current.note", n)));
            lines.add(said.say("bookmark.stale.current.values", o.values().size()));
        } else if (node.isPresent() && node.get() instanceof Node.Folder f) {
            lines.add(said.say("bookmark.stale.current.titled", f.title()));
            lines.add(said.say("bookmark.stale.current.in", in(said, now, id)));
            lines.add(said.say("bookmark.stale.current.fields", f.fields().size()));
        } else if (node.isPresent() && node.get() instanceof Node.Bookmark b) {
            lines.add(said.say("bookmark.stale.current.titled", b.title()));
            lines.add(said.say("bookmark.stale.current.in", in(said, now, id)));
            b.time().ifPresent(t -> lines.add(said.say("bookmark.stale.current.time",
                    t.instant().toString())));
            b.place().ifPresent(p -> lines.add(said.say("bookmark.stale.current.place",
                    p.latitudeDegrees(), p.eastLongitudeDegrees())));
            b.note().ifPresent(n -> lines.add(said.say("bookmark.stale.current.note", n)));
            lines.add(said.say("bookmark.stale.current.values", b.values().size()));
        } else {
            return said.say("bookmark.stale.current.gone");
        }
        return String.join("\n", lines);
    }

    private static String in(InterfaceText said, Library now, String id) {
        return holder(now.root(), id, said.say("bookmark.stale.current.top")).orElse("");
    }

    /** The title of the folder an entry is in. */
    private static Optional<String> holder(List<Node> nodes, String id, String here) {
        for (Node n : nodes) {
            if (n.id().equals(id)) {
                return Optional.of(here);
            }
        }
        for (Node n : nodes) {
            if (n instanceof Node.Folder f) {
                Optional<String> deeper = holder(f.children(), id, f.title());
                if (deeper.isPresent()) {
                    return deeper;
                }
            }
        }
        return Optional.empty();
    }
}
