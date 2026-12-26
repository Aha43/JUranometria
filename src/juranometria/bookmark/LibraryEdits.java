package juranometria.bookmark;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Pure edits of the library's tree, shared by every implementation: each
 * returns a new library and leaves the old one untouched, so a change that
 * cannot be kept is simply not adopted.
 */
final class LibraryEdits {

    private LibraryEdits() {
    }

    static Library insert(Library library, String parentId, int position, Node node) {
        if (library.find(node.id()).isPresent()) {
            throw new IllegalArgumentException("the id " + node.id() + " is already in the library");
        }
        return library.withRoot(childrenOf(library.root(), parentId,
                children -> {
                    List<Node> next = new ArrayList<>(children);
                    next.add(clamp(position, next.size()), node);
                    return next;
                }));
    }

    static Library replace(Library library, String id, Function<Node, Node> change) {
        Node old = library.find(id).orElseThrow(() -> unknown(id));
        Node replacement = change.apply(old);
        return library.withRoot(replaced(library.root(), id, replacement));
    }

    static Library remove(Library library, String id) {
        library.find(id).orElseThrow(() -> unknown(id));
        return library.withRoot(without(library.root(), id));
    }

    static Library removeFolder(Library library, String folderId, BookmarkLibrary.Contents contents) {
        Node node = library.find(folderId).orElseThrow(() -> unknown(folderId));
        if (!(node instanceof Node.Folder folder)) {
            throw new IllegalArgumentException(folderId + " is not a folder");
        }
        if (contents == BookmarkLibrary.Contents.DELETE) {
            return remove(library, folderId);
        }
        return library.withRoot(spliced(library.root(), folder));
    }

    static Library move(Library library, String id, String newParentId, int position) {
        Node node = library.find(id).orElseThrow(() -> unknown(id));
        if (node instanceof Node.Folder f && (f.id().equals(newParentId)
                || new Library("", f.children()).find(newParentId).isPresent())) {
            throw new IllegalArgumentException("a folder cannot move into itself");
        }
        if (!newParentId.equals(BookmarkLibrary.ROOT)
                && !(library.find(newParentId).orElse(null) instanceof Node.Folder)) {
            throw new IllegalArgumentException(newParentId + " is not a folder");
        }
        Library removed = library.withRoot(without(library.root(), id));
        return library.withRoot(childrenOf(removed.root(), newParentId,
                children -> {
                    List<Node> next = new ArrayList<>(children);
                    next.add(clamp(position, next.size()), node);
                    return next;
                }));
    }

    private static int clamp(int position, int size) {
        return Math.max(0, Math.min(position, size));
    }

    private static IllegalArgumentException unknown(String id) {
        return new IllegalArgumentException("no record " + id + " in the library");
    }

    private static List<Node> childrenOf(List<Node> nodes, String parentId,
                                         Function<List<Node>, List<Node>> change) {
        if (parentId.equals(BookmarkLibrary.ROOT)) {
            return change.apply(nodes);
        }
        boolean[] found = {false};
        List<Node> out = edit(nodes, parentId, change, found);
        if (!found[0]) {
            throw new IllegalArgumentException(parentId + " is not a folder");
        }
        return out;
    }

    private static List<Node> edit(List<Node> nodes, String parentId,
                                   Function<List<Node>, List<Node>> change, boolean[] found) {
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) {
            if (n instanceof Node.Folder f) {
                if (f.id().equals(parentId)) {
                    found[0] = true;
                    out.add(f.withChildren(change.apply(f.children())));
                } else {
                    out.add(f.withChildren(edit(f.children(), parentId, change, found)));
                }
            } else {
                out.add(n);
            }
        }
        return out;
    }

    private static List<Node> replaced(List<Node> nodes, String id, Node replacement) {
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) {
            if (n.id().equals(id)) {
                out.add(replacement);
            } else if (n instanceof Node.Folder f) {
                out.add(f.withChildren(replaced(f.children(), id, replacement)));
            } else {
                out.add(n);
            }
        }
        return out;
    }

    private static List<Node> without(List<Node> nodes, String id) {
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) {
            if (n.id().equals(id)) {
                continue;
            }
            if (n instanceof Node.Folder f) {
                out.add(f.withChildren(without(f.children(), id)));
            } else {
                out.add(n);
            }
        }
        return out;
    }

    private static List<Node> spliced(List<Node> nodes, Node.Folder folder) {
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) {
            if (n.id().equals(folder.id())) {
                out.addAll(folder.children());
            } else if (n instanceof Node.Folder f) {
                out.add(f.withChildren(spliced(f.children(), folder)));
            } else {
                out.add(n);
            }
        }
        return out;
    }

    /**
     * The one rule that keeps entered values readable (#753, F-1), run over
     * every edit: a value whose field no folder above its bookmark defines
     * takes the name and type the field had before the edit; a value whose
     * field is defined above carries neither, because the folder does.
     */
    static Library settle(Library before, Library after) {
        return after.withRoot(settled(after.root(), Set.of(), before.fields()));
    }

    private static List<Node> settled(List<Node> nodes, Set<String> reach, Map<String, FieldDefinition> known) {
        List<Node> out = new ArrayList<>();
        for (Node n : nodes) {
            if (n instanceof Node.Folder f) {
                Set<String> inside = new HashSet<>(reach);
                f.fields().forEach(d -> inside.add(d.id()));
                out.add(f.withChildren(settled(f.children(), inside, known)));
            } else if (n instanceof Node.Bookmark b) {
                out.add(b.withValues(b.values().stream().map(v -> settled(v, reach, known)).toList())
                        .withObjects(b.objects().stream().map(o -> o.withValues(
                                o.values().stream().map(v -> settled(v, reach, known)).toList())).toList()));
            } else {
                out.add(n);
            }
        }
        return out;
    }

    private static FieldValue settled(FieldValue v, Set<String> reach, Map<String, FieldDefinition> known) {
        if (reach.contains(v.fieldId())) {
            return new FieldValue(v.fieldId(), v.value());
        }
        FieldDefinition was = known.get(v.fieldId());
        if (v.last().isPresent() || was == null) {
            return v;
        }
        return new FieldValue(v.fieldId(), Optional.of(new FieldValue.Last(was.name(), was.type())), v.value());
    }
}
