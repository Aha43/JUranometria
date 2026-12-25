package juranometria.bookmark;

import java.util.List;
import java.util.Optional;

/**
 * One entry of the library's tree: a folder, a bookmark, or a record
 * this version could not use and keeps exactly as it was read.
 */
public sealed interface Node {

    /** The record's stable identity; empty only for a kept record that had none. */
    String id();

    /**
     * A user folder: the fields it defines for the bookmarks inside it
     * (#753), and its children, both in the user's order.
     */
    record Folder(String id, String title, List<FieldDefinition> fields, List<Node> children)
            implements Node {
        public Folder {
            if (id == null || id.isBlank() || title == null || title.isBlank()) {
                throw new IllegalArgumentException("a folder has an id and a title");
            }
            fields = List.copyOf(fields);
            children = List.copyOf(children);
        }

        /** The same folder with other children; its name and fields stay. */
        Folder withChildren(List<Node> next) {
            return new Folder(id, title, fields, next);
        }
    }

    /**
     * A bookmark: a saved view, optionally enriched (#497). The subjects
     * are in the user's order; the primary is held by identity, never by
     * position, and empty means opening changes no selection. The values are
     * the reader's text for folder fields (#753), each field at most once.
     *
     * <p>An observation - a bookmark with an observation time and a place -
     * may hold objects (#765), in the reader's order. A bookmark that holds
     * objects always has both, so "the observation's time and place" always
     * means something.
     */
    record Bookmark(String id, String title, SavedView view, List<Subject> subjects,
                    Optional<Subject> primary, Optional<ChartTime> time,
                    Optional<Place> place, Optional<String> note,
                    List<FieldValue> values, List<ObservedObject> objects) implements Node {
        public Bookmark {
            if (id == null || id.isBlank() || title == null || title.isBlank() || view == null) {
                throw new IllegalArgumentException("a bookmark has an id, a title and a view");
            }
            subjects = List.copyOf(subjects);
            values = List.copyOf(values);
            objects = List.copyOf(objects);
            if (values.stream().map(FieldValue::fieldId).distinct().count() != values.size()) {
                throw new IllegalArgumentException("a field has one value");
            }
            if (objects.stream().map(ObservedObject::id).distinct().count() != objects.size()) {
                throw new IllegalArgumentException("an object appears once");
            }
            if (!objects.isEmpty() && !canHoldObjects(time, place)) {
                throw new IllegalArgumentException(
                        "a bookmark that holds objects keeps its observation time and its place");
            }
            if (subjects.size() != new java.util.HashSet<>(subjects).size()) {
                throw new IllegalArgumentException("a subject appears once");
            }
            if (primary.isPresent() && !subjects.contains(primary.get())) {
                throw new IllegalArgumentException("the primary is one of the subjects");
            }
        }

        /** A bookmark without objects. */
        public Bookmark(String id, String title, SavedView view, List<Subject> subjects,
                        Optional<Subject> primary, Optional<ChartTime> time,
                        Optional<Place> place, Optional<String> note, List<FieldValue> values) {
            this(id, title, view, subjects, primary, time, place, note, values, List.of());
        }

        /** A bookmark without field values. */
        public Bookmark(String id, String title, SavedView view, List<Subject> subjects,
                        Optional<Subject> primary, Optional<ChartTime> time,
                        Optional<Place> place, Optional<String> note) {
            this(id, title, view, subjects, primary, time, place, note, List.of());
        }

        /** The same bookmark with other values. */
        Bookmark withValues(List<FieldValue> next) {
            return new Bookmark(id, title, view, subjects, primary, time, place, note, next, objects);
        }

        /** The same bookmark holding other objects. */
        Bookmark withObjects(List<ObservedObject> next) {
            return new Bookmark(id, title, view, subjects, primary, time, place, note, values, next);
        }

        /** Whether this bookmark can hold objects (S-1): it has an observation time and a place. */
        public boolean canHoldObjects() {
            return canHoldObjects(time, place);
        }

        /** Whether a bookmark with this time and place can hold objects. */
        public static boolean canHoldObjects(Optional<ChartTime> time, Optional<Place> place) {
            return place.isPresent()
                    && time.filter(t -> t.purpose() == ChartTime.Purpose.OBSERVATION).isPresent();
        }
    }

    /**
     * A record this version cannot use: kept as read, written back
     * unchanged, reported with its reasons, and never opened.
     */
    record Kept(String id, Json.Value raw, List<String> reasons) implements Node {
        public Kept {
            reasons = List.copyOf(reasons);
        }
    }
}
