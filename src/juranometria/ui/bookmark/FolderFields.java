package juranometria.ui.bookmark;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import juranometria.bookmark.BookmarkLibrary;
import juranometria.bookmark.FieldDefinition;
import juranometria.bookmark.FieldValue;
import juranometria.bookmark.Library;
import juranometria.bookmark.Node;

/**
 * The fields a bookmark has in a folder, and what it holds for them (#753):
 * every folder above gives its own, outermost first. Fields of the same
 * name are told apart by the folder they come from; each keeps its own
 * identity and value.
 */
final class FolderFields {

    private FolderFields() {
    }

    /**
     * One field in reach, the folder that defines it, and whether another
     * field in reach has the same name.
     */
    record InReach(FieldDefinition field, String folderId, String folder, boolean nameShared) {

        /** The field's name, with its folder where the name alone is not enough. */
        String named() {
            return nameShared ? field.name() + " (" + folder + ")" : field.name();
        }
    }

    /** A field some bookmarks in a folder keep text for, though no folder defines it now. */
    record Removed(String id, FieldValue.Last last, int bookmarks) {
    }

    /** The fields a bookmark in this folder has. */
    static List<InReach> in(Library library, String folderId, String root) {
        List<Node.Folder> path = library.folderPath(folderId);
        Map<String, Integer> names = new LinkedHashMap<>();
        Map<String, Integer> titles = new LinkedHashMap<>();
        for (Node.Folder f : path) {
            f.fields().forEach(d -> names.merge(d.name().toLowerCase(Locale.ROOT), 1, Integer::sum));
            if (!f.fields().isEmpty()) {
                titles.merge(f.title(), 1, Integer::sum);
            }
        }
        List<InReach> out = new ArrayList<>();
        String here = root;
        for (Node.Folder f : path) {
            here = here + " ▸ " + f.title();
            // Two folders of one title on the path are told apart by the whole path.
            String shown = titles.getOrDefault(f.title(), 0) > 1 ? here : f.title();
            for (FieldDefinition d : f.fields()) {
                out.add(new InReach(d, f.id(), shown, names.get(d.name().toLowerCase(Locale.ROOT)) > 1));
            }
        }
        return out;
    }

    /** The label of a value whose field is out of reach; empty if it never had one. */
    static java.util.Optional<FieldValue.Last> label(Library library, FieldValue value) {
        FieldDefinition known = library.fields().get(value.fieldId());
        return value.last().or(() -> java.util.Optional.ofNullable(known)
                .map(d -> new FieldValue.Last(d.name(), d.type())));
    }

    /**
     * The name of a kept text as shown among the others kept with it: where
     * two share a name, the folder that defines the field is added, if one
     * still does.
     */
    static String keptName(Library library, FieldValue value, java.util.Collection<FieldValue> kept,
                           String unnamed) {
        String name = label(library, value).map(FieldValue.Last::name).orElse(unnamed);
        boolean shared = kept.stream().filter(v -> label(library, v).map(FieldValue.Last::name)
                .orElse(unnamed).equalsIgnoreCase(name)).count() > 1;
        return library.folders().stream()
                .filter(f -> shared && f.fields().stream().anyMatch(d -> d.id().equals(value.fieldId())))
                .findFirst().map(f -> name + " (" + f.title() + ")").orElse(name);
    }

    /** The fields no folder defines that bookmarks inside this folder still keep text for. */
    static List<Removed> removed(Library library, String folderId) {
        if (!(library.find(folderId).orElse(null) instanceof Node.Folder folder)) {
            return List.of();
        }
        Set<String> defined = new HashSet<>(library.fields().keySet());
        Map<String, Removed> out = new LinkedHashMap<>();
        for (Node.Bookmark b : new Library("", folder.children()).bookmarks()) {
            // A bookmark counts once, for its own text or for an object's inside it (#765).
            Map<String, FieldValue.Last> kept = new LinkedHashMap<>();
            for (FieldValue v : everyValue(b)) {
                if (!defined.contains(v.fieldId()) && v.last().isPresent()) {
                    kept.putIfAbsent(v.fieldId(), v.last().get());
                }
            }
            kept.forEach((id, last) -> out.merge(id, new Removed(id, last, 1),
                    (a, one) -> new Removed(a.id(), a.last(), a.bookmarks() + 1)));
        }
        return List.copyOf(out.values());
    }

    /** How many bookmarks inside this folder hold text for a field. */
    static int holding(Library library, String folderId, String fieldId) {
        if (folderId.equals(BookmarkLibrary.ROOT)
                || !(library.find(folderId).orElse(null) instanceof Node.Folder folder)) {
            return 0;
        }
        return (int) new Library("", folder.children()).bookmarks().stream()
                .filter(b -> everyValue(b).stream().anyMatch(v -> v.fieldId().equals(fieldId))).count();
    }

    /** A bookmark's own values and those of the objects it holds. */
    private static List<FieldValue> everyValue(Node.Bookmark b) {
        List<FieldValue> out = new ArrayList<>(b.values());
        b.objects().forEach(o -> out.addAll(o.values()));
        return out;
    }
}
