package juranometria.bookmark;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The bookmark document (#681; schema in docs/decisions/bookmarks.md,
 * section 3, and docs/decisions/bookmark-fields.md for version 2): reading
 * a parsed document into the library, and the library into the canonical document. Reading never
 * throws on content: a record it cannot use is kept with its reasons, a
 * later version is reported and never reinterpreted, and anything that is
 * not ours is said to be not ours.
 */
public final class BookmarkDocument {

    /** The document's own name for itself. */
    public static final String FORMAT = "juranometria-bookmarks";

    /**
     * The latest schema version this application reads. It writes version 1
     * for a library that has never held a field, and version 2 for one that
     * has (#753, F-6; {@link Library#format()}): version 2 adds a folder's
     * {@code fields} and a bookmark's {@code values}, which in a version-1
     * document are unknown members, as they always were. In the same way it
     * writes version 3 for a library that has held an object inside an
     * observation (#765, S-9): version 3 adds a bookmark's {@code objects}.
     */
    public static final int VERSION = Library.WITH_OBJECTS;

    private BookmarkDocument() {
    }

    /** What reading a document came to. */
    public sealed interface Read {
    }

    /** A library this version reads, possibly holding records needing attention. */
    public record Usable(Library library) implements Read {
    }

    /** Not a bookmark document, or one whose envelope is damaged. */
    public record NotOurs(String reason) implements Read {
    }

    /** A later schema: never reinterpreted, never written. */
    public record Newer(int version, String writtenBy) implements Read {
    }

    /** Parses and reads text; malformed JSON is reported as not ours. */
    public static Read read(String text) {
        try {
            return read(Json.parse(text));
        } catch (Json.Malformed malformed) {
            return new NotOurs(malformed.getMessage());
        }
    }

    /** Reads a parsed document. */
    public static Read read(Json.Value document) {
        if (!(document instanceof Json.Obj envelope)) {
            return new NotOurs("the document is not an object");
        }
        Map<String, Json.Value> m = envelope.members();
        if (!(m.get("format") instanceof Json.Str f) || !FORMAT.equals(f.value())) {
            return new NotOurs("the document does not say it is \"" + FORMAT + "\"");
        }
        if (!(m.get("version") instanceof Json.Num v) || !v.lexeme().matches("[1-9][0-9]{0,8}")) {
            return new NotOurs("the document's version is not a whole number");
        }
        int version = Integer.parseInt(v.lexeme());
        String writtenBy = m.get("writtenBy") instanceof Json.Str w ? w.value() : "";
        if (version > VERSION) {
            return new Newer(version, writtenBy);
        }
        if (!(m.get("root") instanceof Json.Arr root)) {
            return new NotOurs("the document has no root list");
        }
        return new Usable(new Library(version, writtenBy,
                nodes(root, new HashSet<>(), version)));
    }

    /** The canonical text of a library. */
    public static String text(Library library) {
        return Json.write(json(library));
    }

    /** The library as the canonical document value. */
    public static Json.Value json(Library library) {
        Map<String, Json.Value> envelope = new LinkedHashMap<>();
        envelope.put("format", new Json.Str(FORMAT));
        envelope.put("version", new Json.Num(Integer.toString(library.format())));
        envelope.put("writtenBy", new Json.Str(library.writtenBy()));
        envelope.put("root", nodesJson(library.root()));
        return new Json.Obj(envelope);
    }

    private static List<Node> nodes(Json.Arr array, Set<String> seen, int version) {
        List<Node> out = new ArrayList<>();
        for (Json.Value item : array.items()) {
            out.add(node(item, seen, version));
        }
        return out;
    }

    private static Node node(Json.Value item, Set<String> seen, int version) {
        boolean fielded = version >= Library.WITH_FIELDS;
        boolean holding = version >= Library.WITH_OBJECTS;
        List<String> why = new ArrayList<>();
        if (!(item instanceof Json.Obj o)) {
            return new Node.Kept("", item, List.of("a record that is not an object"));
        }
        Map<String, Json.Value> m = o.members();
        String id = text(m, "id").orElse("");
        if (id.isBlank()) {
            why.add("no id");
        } else if (!seen.add(id)) {
            why.add("the id " + id + " twice");
        }
        String type = text(m, "type").orElse("");
        if (type.equals("folder")) {
            unknownKeys(m, fielded ? Set.of("type", "id", "title", "fields", "children")
                    : Set.of("type", "id", "title", "children"), why);
            Optional<String> title = text(m, "title").filter(t -> !t.isBlank());
            if (title.isEmpty()) {
                why.add("a folder with no title");
            }
            List<FieldDefinition> fields = fielded ? fields(m.get("fields"), seen, why) : List.of();
            if (!(m.get("children") instanceof Json.Arr kids)) {
                why.add("a folder with no children list");
                return new Node.Kept(id, item, why);
            }
            if (!why.isEmpty()) {
                return new Node.Kept(id, item, why);
            }
            return new Node.Folder(id, title.get(), fields, nodes(kids, seen, version));
        }
        if (!type.equals("bookmark")) {
            why.add(type.isEmpty() ? "no type" : "an unknown type \"" + type + "\"");
            return new Node.Kept(id, item, why);
        }
        Set<String> known = new HashSet<>(Set.of("type", "id", "title", "view", "subjects",
                "primary", "time", "place", "note"));
        if (fielded) {
            known.add("values");
        }
        if (holding) {
            known.add("objects");
        }
        unknownKeys(m, known, why);
        List<FieldValue> values = fielded ? values(m.get("values"), why) : List.of();
        Optional<String> title = text(m, "title").filter(t -> !t.isBlank());
        if (title.isEmpty()) {
            why.add("a bookmark with no title");
        }
        Optional<SavedView> view = view(m.get("view"), why);
        List<Subject> subjects = new ArrayList<>();
        if (m.containsKey("subjects")) {
            if (m.get("subjects") instanceof Json.Arr list) {
                for (Json.Value s : list.items()) {
                    subject(s, why).ifPresent(subject -> {
                        if (subjects.contains(subject)) {
                            why.add("the subject " + subject.kind().token() + " "
                                    + subject.id() + " twice");
                        } else {
                            subjects.add(subject);
                        }
                    });
                }
            } else {
                why.add("subjects that are not a list");
            }
        }
        Optional<Subject> primary = Optional.empty();
        if (m.containsKey("primary")) {
            primary = subject(m.get("primary"), why);
            if (primary.isPresent() && !subjects.contains(primary.get())) {
                why.add("a primary that is not one of the subjects");
            }
        }
        Optional<ChartTime> time = m.containsKey("time") ? time(m.get("time"), why) : Optional.empty();
        Optional<Place> place = m.containsKey("place") ? place(m.get("place"), why) : Optional.empty();
        Optional<String> note = Optional.empty();
        if (m.containsKey("note")) {
            if (m.get("note") instanceof Json.Str s) {
                note = Optional.of(s.value());
            } else {
                why.add("a note that is not text");
            }
        }
        // A whole-sky bookmark keeps its chart time and place (#687,
        // R-11): both derive the page, and a record without them could
        // not be opened as it was saved.
        if (view.isPresent() && view.get().wholeSky()
                && (time.isEmpty() || place.isEmpty())) {
            why.add("a whole-sky bookmark without its chart time and place");
        }
        List<ObservedObject> objects = holding ? objects(m.get("objects"), seen, why) : List.of();
        // Objects are read at their observation's time and place (#765,
        // S-1): a record holding them without both could not show them.
        if (!objects.isEmpty() && !Node.Bookmark.canHoldObjects(time, place)) {
            why.add("objects in a bookmark without an observation time and a place");
        }
        if (!why.isEmpty() || view.isEmpty()) {
            return new Node.Kept(id, item, why);
        }
        return new Node.Bookmark(id, title.get(), view.get(), subjects, primary, time, place, note, values,
                objects);
    }

    private static List<ObservedObject> objects(Json.Value json, Set<String> seen, List<String> why) {
        List<ObservedObject> out = new ArrayList<>();
        if (json == null) {
            return out;
        }
        if (!(json instanceof Json.Arr list) || list.items().isEmpty()) {
            why.add("objects that are not a list with something in it");
            return out;
        }
        for (Json.Value item : list.items()) {
            if (!(item instanceof Json.Obj o)) {
                why.add("an object that is not a record");
                continue;
            }
            Map<String, Json.Value> m = o.members();
            int before = why.size();
            unknownKeys(m, Set.of("id", "title", "view", "target", "note", "values"), why);
            String id = text(m, "id").orElse("");
            if (id.isBlank()) {
                why.add("an object with no id");
            } else if (!seen.add(id)) {
                why.add("the id " + id + " twice");
            }
            Optional<String> title = text(m, "title").filter(t -> !t.isBlank());
            if (title.isEmpty()) {
                why.add("an object with no title");
            }
            Optional<SavedView> view = view(m.get("view"), why);
            Optional<Subject> target = m.containsKey("target") ? subject(m.get("target"), why) : Optional.empty();
            Optional<String> note = Optional.empty();
            if (m.containsKey("note")) {
                if (m.get("note") instanceof Json.Str s) {
                    note = Optional.of(s.value());
                } else {
                    why.add("a note that is not text");
                }
            }
            List<FieldValue> values = values(m.get("values"), why);
            if (why.size() == before && view.isPresent()) {
                out.add(new ObservedObject(id, title.get(), view.get(), target, note, values));
            }
        }
        return out;
    }

    private static List<FieldDefinition> fields(Json.Value json, Set<String> seen, List<String> why) {
        List<FieldDefinition> out = new ArrayList<>();
        if (json == null) {
            return out;
        }
        if (!(json instanceof Json.Arr list) || list.items().isEmpty()) {
            why.add("fields that are not a list with something in it");
            return out;
        }
        for (Json.Value item : list.items()) {
            Map<String, Json.Value> m = item instanceof Json.Obj o ? o.members() : Map.of();
            unknownKeys(m, Set.of("id", "name", "type"), why);
            String id = text(m, "id").orElse("");
            String name = text(m, "name").orElse("");
            String type = text(m, "type").orElse("");
            if (id.isBlank() || name.isBlank() || type.isBlank()) {
                why.add("a field without an id, a name and a type");
            } else if (!seen.add(id)) {
                why.add("the id " + id + " twice");
            } else {
                // A type a later version adds is kept, and shown as text.
                out.add(new FieldDefinition(id, name, type));
            }
        }
        return out;
    }

    private static List<FieldValue> values(Json.Value json, List<String> why) {
        List<FieldValue> out = new ArrayList<>();
        if (json == null) {
            return out;
        }
        if (!(json instanceof Json.Arr list) || list.items().isEmpty()) {
            why.add("values that are not a list with something in it");
            return out;
        }
        Set<String> once = new HashSet<>();
        for (Json.Value item : list.items()) {
            Map<String, Json.Value> m = item instanceof Json.Obj o ? o.members() : Map.of();
            unknownKeys(m, Set.of("id", "name", "type", "value"), why);
            Optional<String> id = text(m, "id").filter(t -> !t.isBlank());
            Optional<String> value = text(m, "value").filter(t -> !t.isBlank());
            Optional<String> name = text(m, "name");
            Optional<String> type = text(m, "type");
            if (id.isEmpty() || value.isEmpty() || name.isPresent() != type.isPresent()
                    || name.filter(String::isBlank).isPresent() || type.filter(String::isBlank).isPresent()) {
                why.add("a value without its field's id and some text");
            } else if (!once.add(id.get())) {
                why.add("two values for the field " + id.get());
            } else {
                out.add(new FieldValue(id.get(), name.map(n -> new FieldValue.Last(n, type.get())), value.get()));
            }
        }
        return out;
    }

    private static void unknownKeys(Map<String, Json.Value> m, Set<String> known, List<String> why) {
        for (String key : m.keySet()) {
            if (!known.contains(key)) {
                why.add("an unknown field \"" + key + "\"");
            }
        }
    }

    private static Optional<String> text(Map<String, Json.Value> m, String key) {
        return m.get(key) instanceof Json.Str s ? Optional.of(s.value()) : Optional.empty();
    }

    private static Optional<Double> number(Map<String, Json.Value> m, String key) {
        return m.get(key) instanceof Json.Num n ? Optional.of(n.asDouble()) : Optional.empty();
    }

    private static Optional<SavedView> view(Json.Value json, List<String> why) {
        if (!(json instanceof Json.Obj o)) {
            why.add("no view");
            return Optional.empty();
        }
        Map<String, Json.Value> m = o.members();
        unknownKeys(m, Set.of("ra", "dec", "field", "mode"), why);
        if (m.containsKey("mode")) {
            // The whole sky (#687, B-2): the one optional member, and
            // the only one such a view carries.
            Optional<String> mode = text(m, "mode");
            boolean good = true;
            if (mode.isEmpty() || !mode.get().equals(SavedView.WHOLE_SKY_MODE)) {
                why.add("a view whose mode is not \"" + SavedView.WHOLE_SKY_MODE + "\"");
                good = false;
            }
            if (m.containsKey("ra") || m.containsKey("dec") || m.containsKey("field")) {
                why.add("a whole-sky view with a centre or a field");
                good = false;
            }
            return good ? Optional.of(SavedView.wholeSkyView()) : Optional.empty();
        }
        Optional<Double> ra = number(m, "ra");
        Optional<Double> dec = number(m, "dec");
        Optional<Double> field = number(m, "field");
        boolean good = true;
        if (ra.isEmpty() || !(ra.get() >= 0 && ra.get() < 360)) {
            why.add("a view whose right ascension is not in [0°, 360°)");
            good = false;
        }
        if (dec.isEmpty() || !(dec.get() >= -90 && dec.get() <= 90)) {
            why.add("a view whose declination is not in [-90°, 90°]");
            good = false;
        }
        if (field.isEmpty() || !SavedView.FIELD_STEPS.contains(field.get())) {
            why.add("a view whose field is not one of the atlas's steps");
            good = false;
        }
        return good ? Optional.of(new SavedView(ra.get(), dec.get(), field.get())) : Optional.empty();
    }

    private static Optional<Subject> subject(Json.Value json, List<String> why) {
        if (!(json instanceof Json.Obj o)) {
            why.add("a subject that is not an object");
            return Optional.empty();
        }
        Map<String, Json.Value> m = o.members();
        unknownKeys(m, Set.of("kind", "id"), why);
        Optional<Subject.Kind> kind = text(m, "kind").flatMap(Subject.Kind::of);
        Optional<String> id = text(m, "id").filter(s -> !s.isBlank());
        if (kind.isEmpty() || id.isEmpty()) {
            why.add("a subject without a known kind and an identity");
            return Optional.empty();
        }
        return Optional.of(new Subject(kind.get(), id.get()));
    }

    private static Optional<ChartTime> time(Json.Value json, List<String> why) {
        if (!(json instanceof Json.Obj o)) {
            why.add("a time that is not an object");
            return Optional.empty();
        }
        Map<String, Json.Value> m = o.members();
        unknownKeys(m, Set.of("instant", "purpose"), why);
        Optional<ChartTime.Purpose> purpose = text(m, "purpose").flatMap(ChartTime.Purpose::of);
        if (purpose.isEmpty()) {
            why.add("a time without the purpose \"event\" or \"observation\"");
        }
        Optional<String> instant = text(m, "instant");
        if (instant.isEmpty() || !instant.get().endsWith("Z")) {
            why.add("a time whose instant is not stated in UTC");
            return Optional.empty();
        }
        try {
            Instant at = Instant.parse(instant.get());
            return purpose.map(p -> new ChartTime(at, p));
        } catch (DateTimeParseException bad) {
            why.add("a time whose instant cannot be read");
            return Optional.empty();
        }
    }

    private static Optional<Place> place(Json.Value json, List<String> why) {
        if (!(json instanceof Json.Obj o)) {
            why.add("a place that is not an object");
            return Optional.empty();
        }
        Map<String, Json.Value> m = o.members();
        unknownKeys(m, Set.of("latitude", "eastLongitude"), why);
        Optional<Double> lat = number(m, "latitude");
        Optional<Double> lon = number(m, "eastLongitude");
        boolean good = true;
        if (lat.isEmpty() || !(lat.get() >= -90 && lat.get() <= 90)) {
            why.add("a place whose latitude is not in [-90°, 90°]");
            good = false;
        }
        if (lon.isEmpty() || !(lon.get() >= -180 && lon.get() <= 180)) {
            why.add("a place whose east longitude is not in [-180°, 180°]");
            good = false;
        }
        return good ? Optional.of(new Place(lat.get(), lon.get())) : Optional.empty();
    }

    private static Json.Arr nodesJson(List<Node> nodes) {
        List<Json.Value> out = new ArrayList<>();
        for (Node n : nodes) {
            out.add(nodeJson(n));
        }
        return new Json.Arr(out);
    }

    private static Json.Value nodeJson(Node node) {
        return switch (node) {
            case Node.Kept k -> k.raw();
            case Node.Folder f -> {
                Map<String, Json.Value> m = new LinkedHashMap<>();
                m.put("type", new Json.Str("folder"));
                m.put("id", new Json.Str(f.id()));
                m.put("title", new Json.Str(f.title()));
                if (!f.fields().isEmpty()) {
                    List<Json.Value> d = new ArrayList<>();
                    for (FieldDefinition field : f.fields()) {
                        Map<String, Json.Value> fm = new LinkedHashMap<>();
                        fm.put("id", new Json.Str(field.id()));
                        fm.put("name", new Json.Str(field.name()));
                        fm.put("type", new Json.Str(field.type()));
                        d.add(new Json.Obj(fm));
                    }
                    m.put("fields", new Json.Arr(d));
                }
                m.put("children", nodesJson(f.children()));
                yield new Json.Obj(m);
            }
            case Node.Bookmark b -> {
                Map<String, Json.Value> m = new LinkedHashMap<>();
                m.put("type", new Json.Str("bookmark"));
                m.put("id", new Json.Str(b.id()));
                m.put("title", new Json.Str(b.title()));
                m.put("view", viewJson(b.view()));
                if (!b.subjects().isEmpty()) {
                    List<Json.Value> s = new ArrayList<>();
                    for (Subject subject : b.subjects()) {
                        s.add(subjectJson(subject));
                    }
                    m.put("subjects", new Json.Arr(s));
                }
                b.primary().ifPresent(p -> m.put("primary", subjectJson(p)));
                b.time().ifPresent(t -> {
                    Map<String, Json.Value> tm = new LinkedHashMap<>();
                    tm.put("instant", new Json.Str(t.instant().toString()));
                    tm.put("purpose", new Json.Str(t.purpose().token()));
                    m.put("time", new Json.Obj(tm));
                });
                b.place().ifPresent(p -> {
                    Map<String, Json.Value> pm = new LinkedHashMap<>();
                    pm.put("latitude", Json.Num.of(p.latitudeDegrees()));
                    pm.put("eastLongitude", Json.Num.of(p.eastLongitudeDegrees()));
                    m.put("place", new Json.Obj(pm));
                });
                b.note().ifPresent(n -> m.put("note", new Json.Str(n)));
                if (!b.values().isEmpty()) {
                    m.put("values", valuesJson(b.values()));
                }
                if (!b.objects().isEmpty()) {
                    List<Json.Value> os = new ArrayList<>();
                    for (ObservedObject object : b.objects()) {
                        os.add(objectJson(object));
                    }
                    m.put("objects", new Json.Arr(os));
                }
                yield new Json.Obj(m);
            }
        };
    }

    private static Json.Value objectJson(ObservedObject object) {
        Map<String, Json.Value> om = new LinkedHashMap<>();
        om.put("id", new Json.Str(object.id()));
        om.put("title", new Json.Str(object.title()));
        om.put("view", viewJson(object.view()));
        object.target().ifPresent(t -> om.put("target", subjectJson(t)));
        object.note().ifPresent(n -> om.put("note", new Json.Str(n)));
        if (!object.values().isEmpty()) {
            om.put("values", valuesJson(object.values()));
        }
        return new Json.Obj(om);
    }

    /**
     * The version of one entry (#783): a checksum of its own content as
     * this document writes it. A folder's is its title and its fields but
     * not what it holds; a bookmark's is everything but the objects inside
     * it, which have versions of their own. It is computed and never
     * stored, so the format is untouched, and two programs reading the
     * same document compute the same value. An edit names the version it
     * started from, and is refused if the entry has another by then.
     */
    public static String version(Node node) {
        Json.Value own = switch (node) {
            case Node.Kept k -> k.raw();
            case Node.Folder f -> nodeJson(new Node.Folder(f.id(), f.title(), f.fields(), List.of()));
            case Node.Bookmark b -> nodeJson(b.withObjects(List.of()));
        };
        return checksum(own);
    }

    /** The version of an object inside an observation; see {@link #version(Node)}. */
    public static String version(ObservedObject object) {
        return checksum(objectJson(object));
    }

    private static String checksum(Json.Value value) {
        try {
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(Json.write(value).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static Json.Value viewJson(SavedView view) {
        Map<String, Json.Value> v = new LinkedHashMap<>();
        if (view.wholeSky()) {
            // The one optional member (#687, B-2); no centre
            // and no field are written, because none is stored.
            v.put("mode", new Json.Str(SavedView.WHOLE_SKY_MODE));
        } else {
            v.put("ra", Json.Num.of(view.raDegrees()));
            v.put("dec", Json.Num.of(view.decDegrees()));
            v.put("field", Json.Num.of(view.fieldWidthDegrees()));
        }
        return new Json.Obj(v);
    }

    private static Json.Value valuesJson(List<FieldValue> values) {
        List<Json.Value> vs = new ArrayList<>();
        for (FieldValue value : values) {
            Map<String, Json.Value> vm = new LinkedHashMap<>();
            vm.put("id", new Json.Str(value.fieldId()));
            value.last().ifPresent(l -> {
                vm.put("name", new Json.Str(l.name()));
                vm.put("type", new Json.Str(l.type()));
            });
            vm.put("value", new Json.Str(value.value()));
            vs.add(new Json.Obj(vm));
        }
        return new Json.Arr(vs);
    }

    private static Json.Value subjectJson(Subject s) {
        Map<String, Json.Value> m = new LinkedHashMap<>();
        m.put("kind", new Json.Str(s.kind().token()));
        m.put("id", new Json.Str(s.id()));
        return new Json.Obj(m);
    }
}
