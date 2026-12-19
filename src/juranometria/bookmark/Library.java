package juranometria.bookmark;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The whole library: the permanent root's children in the user's order,
 * the version that last wrote it, and the document format it is kept in.
 * The root itself is never stored as text; the interface names it
 * *Bookmarks* / *Bokmerker*.
 *
 * <p><b>The format</b> (#753, ruled F-6). A library is kept in format 1
 * until it first holds a field or a field's value, and in format 2 from
 * then on - also after the last field is removed. A library without fields
 * is therefore written exactly as every earlier JUranometria wrote it.
 */
public record Library(int format, String writtenBy, List<Node> root) {

    /** The first format, without fields. */
    public static final int PLAIN = 1;
    /** The format that holds folder fields and their values. */
    public static final int WITH_FIELDS = 2;

    /** A library with nothing in it, as a new profile starts. */
    public static Library empty(String writtenBy) {
        return new Library(writtenBy, List.of());
    }

    /** A library in the first format that can hold these entries. */
    public Library(String writtenBy, List<Node> root) {
        this(PLAIN, writtenBy, root);
    }

    public Library {
        writtenBy = writtenBy == null ? "" : writtenBy;
        root = List.copyOf(root);
        if (format < WITH_FIELDS && holdsFields(root)) {
            format = WITH_FIELDS;
        }
    }

    /** The same library holding other entries; its format is never lowered. */
    Library withRoot(List<Node> next) {
        return new Library(format, writtenBy, next);
    }

    /** The same library, written by this version. */
    Library writtenBy(String version) {
        return new Library(format, version, root);
    }

    private static boolean holdsFields(List<Node> nodes) {
        for (Node n : nodes) {
            if (n instanceof Node.Folder f && (!f.fields().isEmpty() || holdsFields(f.children()))
                    || n instanceof Node.Bookmark b && !b.values().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Every bookmark, depth first in the user's order. */
    public List<Node.Bookmark> bookmarks() {
        return collect(root, Node.Bookmark.class);
    }

    /** Every folder, depth first. */
    public List<Node.Folder> folders() {
        return collect(root, Node.Folder.class);
    }

    /** Every record needing attention, depth first. */
    public List<Node.Kept> kept() {
        return collect(root, Node.Kept.class);
    }

    /** The node with this id, wherever it is. */
    public Optional<Node> find(String id) {
        return pathTo(root, id).map(path -> path.get(path.size() - 1));
    }

    /**
     * The folders from the top of the library down to this one, itself
     * last; empty for the root, or for an id that is not a folder's.
     */
    public List<Node.Folder> folderPath(String folderId) {
        List<Node> path = pathTo(root, folderId).orElse(List.of());
        if (path.isEmpty() || !(path.get(path.size() - 1) instanceof Node.Folder)) {
            return List.of();
        }
        return path.stream().map(n -> (Node.Folder) n).toList();
    }

    /** Every field the library defines, by its identity. */
    public Map<String, FieldDefinition> fields() {
        Map<String, FieldDefinition> out = new LinkedHashMap<>();
        for (Node.Folder f : folders()) {
            f.fields().forEach(d -> out.put(d.id(), d));
        }
        return out;
    }

    private static Optional<List<Node>> pathTo(List<Node> nodes, String id) {
        for (Node n : nodes) {
            if (n.id().equals(id)) {
                return Optional.of(List.of(n));
            }
            if (n instanceof Node.Folder f) {
                Optional<List<Node>> inner = pathTo(f.children(), id);
                if (inner.isPresent()) {
                    List<Node> path = new ArrayList<>();
                    path.add(n);
                    path.addAll(inner.get());
                    return Optional.of(path);
                }
            }
        }
        return Optional.empty();
    }

    private static <T extends Node> List<T> collect(List<Node> nodes, Class<T> type) {
        List<T> out = new ArrayList<>();
        for (Node n : nodes) {
            if (type.isInstance(n)) {
                out.add(type.cast(n));
            }
            if (n instanceof Node.Folder f) {
                out.addAll(collect(f.children(), type));
            }
        }
        return out;
    }
}
