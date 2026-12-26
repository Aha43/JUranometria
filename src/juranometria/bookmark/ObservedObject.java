package juranometria.bookmark;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * One thing bookmarked inside an observation (#765, ruled S-1 to S-10): a
 * title, a view that frames it, optionally the object it is, a note and
 * field values of its own. It has no time and no place: those are its
 * observation's, read from it whenever the object is shown or opened, and
 * never stored here. It holds nothing under it.
 *
 * <p>The target is optional (S-2): something the atlas does not hold is
 * marked by its view alone.
 */
public record ObservedObject(String id, String title, SavedView view, Optional<Subject> target,
                             Optional<String> note, List<FieldValue> values) {

    public ObservedObject {
        if (id == null || id.isBlank() || title == null || title.isBlank() || view == null) {
            throw new IllegalArgumentException("an object has an id, a title and a view");
        }
        values = List.copyOf(values);
        if (values.stream().map(FieldValue::fieldId).distinct().count() != values.size()) {
            throw new IllegalArgumentException("a field has one value");
        }
    }

    /** The same object with other values. */
    ObservedObject withValues(List<FieldValue> next) {
        return new ObservedObject(id, title, view, target, note, next);
    }

    /**
     * The values the object shows (S-4): its own, in their order, and then
     * its observation's for every field it has no value of its own for.
     */
    public List<FieldValue> shown(Node.Bookmark observation) {
        List<FieldValue> out = new ArrayList<>(values);
        Set<String> own = new HashSet<>();
        values.forEach(v -> own.add(v.fieldId()));
        observation.values().stream().filter(v -> !own.contains(v.fieldId())).forEach(out::add);
        return out;
    }

    /** Whether the value shown for a field is the observation's and not the object's own. */
    public boolean takes(String fieldId) {
        return values.stream().noneMatch(v -> v.fieldId().equals(fieldId));
    }

    /**
     * The object as the chart opens it and the table lists it (S-8): the
     * observation's time and place, the object's own view, its target as
     * the one subject and the main object, and the values it shows.
     */
    public Node.Bookmark opening(Node.Bookmark observation) {
        return new Node.Bookmark(id, title, view, target.map(List::of).orElse(List.of()), target,
                observation.time(), observation.place(), note, shown(observation));
    }
}
