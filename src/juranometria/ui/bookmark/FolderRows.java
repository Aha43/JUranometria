package juranometria.ui.bookmark;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.ChartTime;
import juranometria.bookmark.FieldDefinition;
import juranometria.bookmark.Library;
import juranometria.bookmark.Node;
import juranometria.bookmark.ObservedObject;

/**
 * What a folder's table lists (#757): every bookmark in the folder and in
 * the folders inside it, each with the folder path below the opened one,
 * and the fields those inner folders define. A reading of the library
 * and nothing more: it stores nothing and changes nothing.
 */
final class FolderRows {

    private FolderRows() {
    }

    /**
     * One row of the subtree; the path is empty for a bookmark directly in
     * the opened folder. For an object inside an observation (#765) the
     * bookmark is the object as it opens - the observation's time and place,
     * its own view and target, the values it shows - and {@code held} says
     * which object of which observation it is.
     */
    record Row(Node.Bookmark bookmark, String folderId, List<String> path, Optional<Library.Held> held) {
        Row {
            path = List.copyOf(path);
        }

        Row(Node.Bookmark bookmark, String folderId, List<String> path) {
            this(bookmark, folderId, path, Optional.empty());
        }
    }

    /** A field defined by a folder inside the opened one, with that folder's path below it. */
    record Below(FieldDefinition field, String folderId, List<String> path) {
        Below {
            path = List.copyOf(path);
        }
    }

    /** The opened folder's children; empty if it is no longer in the library. */
    static Optional<List<Node>> children(Library library, String folderId) {
        if (BookmarkLibrary.ROOT.equals(folderId)) {
            return Optional.of(library.root());
        }
        return library.find(folderId).filter(Node.Folder.class::isInstance)
                .map(n -> ((Node.Folder) n).children());
    }

    /** The rows in the table's first order: newest saved time first, untimed last, otherwise as the library has them. */
    static List<Row> rows(Library library, String folderId) {
        return rows(library, folderId, false);
    }

    /**
     * The rows, with or without the objects inside the observations (S-5):
     * with them, each observation is followed by its objects in their stored
     * order (S-6).
     */
    static List<Row> rows(Library library, String folderId, boolean objects) {
        List<Row> out = new ArrayList<>();
        children(library, folderId).ifPresent(children -> collect(children, folderId, List.of(), out));
        out.sort(Comparator.comparing((Row r) -> r.bookmark().time().isEmpty())
                .thenComparing(r -> r.bookmark().time().map(ChartTime::instant).orElse(null),
                        Comparator.nullsLast(Comparator.reverseOrder())));
        if (!objects) {
            return out;
        }
        List<Row> all = new ArrayList<>();
        for (Row r : out) {
            all.add(r);
            for (ObservedObject o : r.bookmark().objects()) {
                all.add(new Row(o.opening(r.bookmark()), r.folderId(), r.path(),
                        Optional.of(new Library.Held(r.bookmark(), o))));
            }
        }
        return all;
    }

    /** How many objects the observations of the subtree hold. */
    static int objects(Library library, String folderId) {
        return rows(library, folderId).stream().mapToInt(r -> r.bookmark().objects().size()).sum();
    }

    private static void collect(List<Node> nodes, String folderId, List<String> path, List<Row> out) {
        for (Node n : nodes) {
            if (n instanceof Node.Bookmark b) {
                out.add(new Row(b, folderId, path));
            } else if (n instanceof Node.Folder f) {
                List<String> inner = new ArrayList<>(path);
                inner.add(f.title());
                collect(f.children(), f.id(), inner, out);
            }
        }
    }

    /** The fields defined by folders inside the opened one, in the library's order. */
    static List<Below> below(Library library, String folderId) {
        List<Below> out = new ArrayList<>();
        children(library, folderId).ifPresent(children -> fields(children, List.of(), out));
        return out;
    }

    private static void fields(List<Node> nodes, List<String> path, List<Below> out) {
        for (Node n : nodes) {
            if (n instanceof Node.Folder f) {
                List<String> inner = new ArrayList<>(path);
                inner.add(f.title());
                for (FieldDefinition d : f.fields()) {
                    out.add(new Below(d, f.id(), inner));
                }
                fields(f.children(), inner, out);
            }
        }
    }
}
