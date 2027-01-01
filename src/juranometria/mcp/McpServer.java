package juranometria.mcp;

import java.io.IOException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import juranometria.bookmark.Json;
import juranometria.bookmark.Place;
import juranometria.bookmark.SavedView;
import juranometria.bookmark.Subject;
import juranometria.bookmark.integration.BookmarkOperations;
import juranometria.bookmark.integration.BookmarkOperations.Refused;

/**
 * The bookmark operations as Model Context Protocol tools (#781;
 * docs/decisions/bookmark-integration.md, section 10). One line of JSON
 * in, at most one line out: no stream, no socket, no state but which of
 * the protocol's two openings the client used.
 *
 * <p>It holds no rule about bookmarks. It turns a tool call's arguments
 * into the operations' records and their results into JSON, and a
 * refusal into a tool result that says why. What may be read and
 * written is decided in {@link BookmarkOperations}.
 *
 * <p>Both openings are answered: a client of the 2026-07-28 revision
 * sends its version with every request and may ask
 * {@code server/discover}; an earlier client opens with
 * {@code initialize}, after which requests carry no version.
 */
public final class McpServer {

    /** The stateless revision this server implements. */
    static final String MODERN = "2026-07-28";
    /** The revisions answered by the {@code initialize} handshake, newest first. */
    static final List<String> LEGACY = List.of("2025-11-25", "2025-06-18", "2025-03-26", "2024-11-05");

    private static final String META_VERSION = "io.modelcontextprotocol/protocolVersion";
    private static final String META_SERVER = "io.modelcontextprotocol/serverInfo";

    /**
     * What a client's model is told about these tools: one paragraph of
     * English, by the protocol's own convention, kept as a resource so it
     * is read and reviewed as the text it is.
     */
    private static final String INSTRUCTIONS = instructions();

    private static String instructions() {
        try (java.io.InputStream in = McpServer.class.getResourceAsStream(
                "/resources/mcp/instructions.txt")) {
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).strip();
        } catch (IOException | NullPointerException missing) {
            throw new IllegalStateException("the adapter's instructions are not in this build", missing);
        }
    }

    private final BookmarkOperations operations;
    private final String version;
    private boolean legacy;

    public McpServer(BookmarkOperations operations, String version) {
        this.operations = operations;
        this.version = version;
    }

    /** Answers one line; empty when the line asks for no answer. */
    public Optional<String> handle(String line) {
        Json.Value message;
        try {
            message = Json.parse(line);
        } catch (Json.Malformed malformed) {
            return Optional.of(error(new Json.Null(), -32700, "Parse error: " + malformed.getMessage(),
                    null));
        }
        if (!(message instanceof Json.Obj request)
                || !(request.members().get("method") instanceof Json.Str methodName)) {
            return Optional.of(error(new Json.Null(), -32600, "Invalid request: one JSON-RPC request"
                    + " object a line", null));
        }
        Json.Value id = request.members().get("id");
        if (id == null) {
            return Optional.empty(); // a notification: nothing is answered
        }
        Json.Obj params = request.members().get("params") instanceof Json.Obj p ? p
                : new Json.Obj(Map.of());
        String method = methodName.value();
        if (method.equals("initialize")) {
            legacy = true;
            String asked = text(params, "protocolVersion").orElse("");
            Map<String, Json.Value> result = new LinkedHashMap<>();
            result.put("protocolVersion", new Json.Str(LEGACY.contains(asked) ? asked : LEGACY.get(0)));
            result.put("capabilities", capabilities());
            result.put("serverInfo", serverInfo());
            result.put("instructions", new Json.Str(INSTRUCTIONS));
            return Optional.of(result(id, result));
        }
        if (method.equals("ping")) {
            return Optional.of(result(id, new LinkedHashMap<>()));
        }
        if (!legacy) {
            Optional<String> asked = params.members().get("_meta") instanceof Json.Obj meta
                    ? text(meta, META_VERSION) : Optional.empty();
            if (asked.isEmpty()) {
                return Optional.of(error(id, -32602, "Invalid params: _meta." + META_VERSION
                        + " is required", null));
            }
            if (!asked.get().equals(MODERN)) {
                Map<String, Json.Value> data = new LinkedHashMap<>();
                List<Json.Value> supported = new ArrayList<>();
                supported.add(new Json.Str(MODERN));
                LEGACY.forEach(v -> supported.add(new Json.Str(v)));
                data.put("supported", new Json.Arr(supported));
                data.put("requested", new Json.Str(asked.get()));
                return Optional.of(error(id, -32022, "Unsupported protocol version",
                        new Json.Obj(data)));
            }
        }
        switch (method) {
            case "server/discover" -> {
                Map<String, Json.Value> result = new LinkedHashMap<>();
                result.put("supportedVersions", new Json.Arr(List.of(new Json.Str(MODERN))));
                result.put("capabilities", capabilities());
                result.put("instructions", new Json.Str(INSTRUCTIONS));
                result.put("ttlMs", new Json.Num("3600000"));
                result.put("cacheScope", new Json.Str("private"));
                return Optional.of(result(id, result));
            }
            case "tools/list" -> {
                Map<String, Json.Value> result = new LinkedHashMap<>();
                result.put("tools", Tools.list());
                if (!legacy) {
                    result.put("ttlMs", new Json.Num("3600000"));
                    result.put("cacheScope", new Json.Str("private"));
                }
                return Optional.of(result(id, result));
            }
            case "tools/call" -> {
                String name = text(params, "name").orElse("");
                if (!Tools.NAMES.contains(name)) {
                    return Optional.of(error(id, -32602, "Unknown tool: " + name, null));
                }
                Json.Obj arguments = params.members().get("arguments") instanceof Json.Obj a ? a
                        : new Json.Obj(Map.of());
                return Optional.of(result(id, call(name, arguments)));
            }
            default -> {
                return Optional.of(error(id, -32601, "Method not found: " + method, null));
            }
        }
    }

    // ------------------------------------------------------------- tools

    private Map<String, Json.Value> call(String name, Json.Obj arguments) {
        try {
            Json.Value answer = switch (name) {
                case "library_status" -> status();
                case "library_read" -> read(arguments);
                case "atlas_lookup" -> lookup(arguments);
                case "task_list" -> tasks();
                case "task_open" -> open(arguments);
                default -> put(arguments);
            };
            Map<String, Json.Value> result = new LinkedHashMap<>();
            result.put("content", content(compact(answer)));
            result.put("structuredContent", answer);
            result.put("isError", new Json.Bool(false));
            return result;
        } catch (Refused | Unusable why) {
            return failed(why.getMessage());
        } catch (IOException | RuntimeException failure) {
            return failed("JUranometria could not do this: " + failure.getMessage()
                    + ". Nothing is assumed to have been saved; library_status says how things stand.");
        }
    }

    private static Map<String, Json.Value> failed(String why) {
        Map<String, Json.Value> result = new LinkedHashMap<>();
        result.put("content", content(why));
        result.put("isError", new Json.Bool(true));
        return result;
    }

    private static Json.Value content(String text) {
        Map<String, Json.Value> item = new LinkedHashMap<>();
        item.put("type", new Json.Str("text"));
        item.put("text", new Json.Str(text));
        return new Json.Arr(List.of(new Json.Obj(item)));
    }

    /** Arguments that are not what the tool takes; said to the caller as the tool's answer. */
    private static final class Unusable extends Exception {
        private static final long serialVersionUID = 1L;

        Unusable(String why) {
            super(why);
        }
    }

    private Json.Value status() throws IOException {
        BookmarkOperations.Status s = operations.status();
        Map<String, Json.Value> out = new LinkedHashMap<>();
        out.put("integration", new Json.Str(s.enabled() ? "on" : "off"));
        if (!s.enabled()) {
            out.put("how_to_turn_on", new Json.Str(BookmarkOperations.offWords()));
        }
        out.put("reading", new Json.Str(s.reading().token()));
        out.put("library", new Json.Str(s.library()));
        if (!s.words().isEmpty()) {
            out.put("library_note", new Json.Str(s.words()));
        }
        if (s.enabled() && s.library().equals("available")) {
            out.put("format", number(s.format()));
            out.put("bookmarks", number(s.bookmarks()));
            out.put("folders", number(s.folders()));
        }
        out.put("juranometria", new Json.Str(s.application()));
        return new Json.Obj(out);
    }

    private Json.Value read(Json.Obj arguments) throws Refused, IOException {
        List<Json.Value> entries = new ArrayList<>();
        for (BookmarkOperations.Entry e : operations.read(text(arguments, "folder"))) {
            Map<String, Json.Value> out = new LinkedHashMap<>();
            out.put("id", new Json.Str(e.id()));
            out.put("in", new Json.Str(e.in()));
            out.put("kind", new Json.Str(e.kind()));
            out.put("title", new Json.Str(e.title()));
            e.key().ifPresent(k -> out.put("key", new Json.Str(k)));
            e.version().ifPresent(v -> out.put("version", new Json.Str(v)));
            if (e.entries() > 0) {
                out.put("entries", number(e.entries()));
            }
            if (e.detail().isPresent()) {
                BookmarkOperations.Detail d = e.detail().get();
                d.subject().ifPresent(s -> out.put("subject", subject(s)));
                d.view().ifPresent(v -> out.put("view", view(v)));
                d.time().ifPresent(t -> out.put("time", new Json.Str(t.toString())));
                d.place().ifPresent(p -> out.put("place", place(p)));
                d.note().ifPresent(n -> out.put("note", new Json.Str(n)));
                if (!d.values().isEmpty()) {
                    Map<String, Json.Value> values = new LinkedHashMap<>();
                    d.values().forEach((k, v) -> values.put(k, new Json.Str(v)));
                    out.put("values", new Json.Obj(values));
                }
            }
            entries.add(new Json.Obj(out));
        }
        return new Json.Obj(Map.of("entries", new Json.Arr(entries)));
    }

    private Json.Value lookup(Json.Obj arguments) throws Refused, IOException, Unusable {
        BookmarkOperations.Lookup found = operations.lookup(required(arguments, "query"));
        Map<String, Json.Value> out = new LinkedHashMap<>();
        out.put("answer", new Json.Str(found.answer().name().toLowerCase(java.util.Locale.ROOT)));
        if (!found.reason().isEmpty()) {
            out.put("reason", new Json.Str(found.reason()));
        }
        List<Json.Value> candidates = new ArrayList<>();
        for (BookmarkOperations.Candidate c : found.candidates()) {
            Map<String, Json.Value> one = new LinkedHashMap<>();
            one.put("label", new Json.Str(c.label()));
            one.put("subject", subject(c.subject()));
            one.put("ra", Json.Num.of(c.raDegrees()));
            one.put("dec", Json.Num.of(c.decDegrees()));
            one.put("described", new Json.Str(c.described()));
            candidates.add(new Json.Obj(one));
        }
        out.put(found.answer() == BookmarkOperations.Answer.EXACT ? "match" : "candidates",
                found.answer() == BookmarkOperations.Answer.EXACT ? candidates.get(0)
                        : new Json.Arr(candidates));
        return new Json.Obj(out);
    }

    private Json.Value tasks() throws Refused, IOException {
        List<Json.Value> tasks = new ArrayList<>();
        for (BookmarkOperations.TaskInfo t : operations.tasks()) {
            Map<String, Json.Value> out = new LinkedHashMap<>();
            out.put("task", new Json.Str(t.task()));
            out.put("key", new Json.Str(t.key()));
            out.put("title", new Json.Str(t.title()));
            out.put("made", new Json.Str(t.made().toString()));
            out.put("state", new Json.Str(t.present() ? "open" : "over"));
            if (t.present()) {
                out.put("folder", new Json.Str(t.folder()));
                out.put("inside", new Json.Arr(t.path().stream()
                        .map(p -> (Json.Value) new Json.Str(p)).toList()));
                out.put("entries", number(t.entries()));
            }
            tasks.add(new Json.Obj(out));
        }
        return new Json.Obj(Map.of("tasks", new Json.Arr(tasks)));
    }

    private Json.Value open(Json.Obj arguments) throws Refused, IOException, Unusable {
        BookmarkOperations.Opened opened = operations.openTask(required(arguments, "key"),
                required(arguments, "title"), flag(arguments, "start_over"));
        Map<String, Json.Value> out = new LinkedHashMap<>();
        if (opened.over()) {
            out.put("state", new Json.Str("over"));
            out.put("note", new Json.Str("The owner deleted this task's review folder, so the task is"
                    + " over. Ask the owner; only if they say so, call again with start_over."));
            return new Json.Obj(out);
        }
        out.put("state", new Json.Str(opened.made() ? "made" : "found"));
        out.put("task", new Json.Str(opened.task()));
        out.put("folder", new Json.Str(opened.folder()));
        return new Json.Obj(out);
    }

    private Json.Value put(Json.Obj arguments) throws Refused, IOException, Unusable {
        String task = required(arguments, "task");
        if (!(arguments.members().get("items") instanceof Json.Arr given)) {
            throw new Unusable("items is a list of entries");
        }
        List<BookmarkOperations.Item> items = new ArrayList<>();
        for (Json.Value value : given.items()) {
            if (!(value instanceof Json.Obj item)) {
                throw new Unusable("every item is an object");
            }
            items.add(item(item));
        }
        List<Json.Value> results = new ArrayList<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (BookmarkOperations.Result r : operations.put(task, items)) {
            String outcome = r.outcome().name().toLowerCase(java.util.Locale.ROOT);
            counts.merge(outcome, 1, Integer::sum);
            Map<String, Json.Value> out = new LinkedHashMap<>();
            out.put("key", new Json.Str(r.key()));
            out.put("outcome", new Json.Str(outcome));
            out.put("id", new Json.Str(r.id()));
            if (!r.notes().isEmpty()) {
                out.put("notes", new Json.Arr(r.notes().stream()
                        .map(n -> (Json.Value) new Json.Str(n)).toList()));
            }
            results.add(new Json.Obj(out));
        }
        Map<String, Json.Value> summary = new LinkedHashMap<>();
        counts.forEach((k, n) -> summary.put(k, number(n)));
        Map<String, Json.Value> out = new LinkedHashMap<>();
        out.put("summary", new Json.Obj(summary));
        out.put("results", new Json.Arr(results));
        out.put("meaning", new Json.Str("yours: the owner edited it, kept as theirs. accepted: the"
                + " owner moved it out of the review folder. removed: the owner deleted it."
                + " interrupted: an earlier call may not have finished; not made or replaced."
                + " orphaned: its folder or observation is no longer in the review folder."
                + " Tell the owner about these; do not override them unless the owner asks, and"
                + " when an edit is replaced, tell the owner what of theirs was replaced."));
        return new Json.Obj(out);
    }

    private static BookmarkOperations.Item item(Json.Obj item) throws Unusable {
        String key = required(item, "key");
        BookmarkOperations.Kind kind = switch (required(item, "kind")) {
            case "folder" -> BookmarkOperations.Kind.FOLDER;
            case "bookmark" -> BookmarkOperations.Kind.BOOKMARK;
            case "observation" -> BookmarkOperations.Kind.OBSERVATION;
            case "object" -> BookmarkOperations.Kind.OBJECT;
            default -> throw new Unusable(key + ": kind is folder, bookmark, observation or object");
        };
        Optional<Subject> subject = Optional.empty();
        if (item.members().get("subject") instanceof Json.Obj s) {
            Subject.Kind of = switch (required(s, "kind")) {
                case "star" -> Subject.Kind.STAR;
                case "deep-sky" -> Subject.Kind.DEEP_SKY;
                case "body" -> Subject.Kind.BODY;
                default -> throw new Unusable(key + ": a subject's kind is star or deep-sky");
            };
            subject = Optional.of(new Subject(of, required(s, "id")));
        }
        Optional<BookmarkOperations.View> view = Optional.empty();
        if (item.members().get("view") instanceof Json.Obj v) {
            view = Optional.of(new BookmarkOperations.View(number(v, "ra", key), number(v, "dec", key),
                    number(v, "field", key)));
        }
        Optional<Instant> time = Optional.empty();
        Optional<String> when = text(item, "time");
        if (when.isPresent()) {
            try {
                time = Optional.of(Instant.parse(when.get()));
            } catch (DateTimeParseException notATime) {
                throw new Unusable(key + ": time is an instant in UTC, like 2026-12-29T19:42:10Z");
            }
        }
        Optional<Place> place = Optional.empty();
        if (item.members().get("place") instanceof Json.Obj p) {
            try {
                place = Optional.of(new Place(number(p, "latitude", key), number(p, "longitude", key)));
            } catch (IllegalArgumentException invalid) {
                throw new Unusable(key + ": " + invalid.getMessage());
            }
        }
        Map<String, String> values = new LinkedHashMap<>();
        if (item.members().get("values") instanceof Json.Obj given) {
            for (Map.Entry<String, Json.Value> e : given.members().entrySet()) {
                if (!(e.getValue() instanceof Json.Str text)) {
                    throw new Unusable(key + ": a field's value is text");
                }
                values.put(e.getKey(), text.value());
            }
        }
        return new BookmarkOperations.Item(key, kind, text(item, "in"), text(item, "title").orElse(""),
                subject, view, flag(item, "whole_sky"), time, place, text(item, "note"), values,
                replaceVersion(item, key), flag(item, "make_again"));
    }

    /**
     * The version a caller read and means to replace. A bare yes is
     * refused: replacing is of one version the caller has seen, never of
     * whatever happens to be there.
     */
    private static Optional<String> replaceVersion(Json.Obj item, String key) throws Unusable {
        if (item.members().containsKey("replace")) {
            throw new Unusable(key + ": replace is not taken. To replace an entry the owner edited,"
                    + " read it with library_read and give its version as replace_version, after"
                    + " the owner has agreed to lose that edit.");
        }
        Json.Value given = item.members().get("replace_version");
        if (given == null || given instanceof Json.Null) {
            return Optional.empty();
        }
        if (given instanceof Json.Str version && !version.value().isBlank()) {
            return Optional.of(version.value());
        }
        throw new Unusable(key + ": replace_version is the entry's version as library_read gave it");
    }

    // ------------------------------------------------------------ helpers

    private static Optional<String> text(Json.Obj from, String name) {
        return from.members().get(name) instanceof Json.Str s ? Optional.of(s.value())
                : Optional.empty();
    }

    private static String required(Json.Obj from, String name) throws Unusable {
        return text(from, name).orElseThrow(() -> new Unusable(name + " is required, as text"));
    }

    private static boolean flag(Json.Obj from, String name) {
        return from.members().get(name) instanceof Json.Bool b && b.value();
    }

    private static double number(Json.Obj from, String name, String key) throws Unusable {
        if (from.members().get(name) instanceof Json.Num n) {
            return n.asDouble();
        }
        throw new Unusable(key + ": " + name + " is a number, in degrees");
    }

    private static Json.Value number(int value) {
        return new Json.Num(Integer.toString(value));
    }

    private static Json.Value subject(Subject subject) {
        Map<String, Json.Value> out = new LinkedHashMap<>();
        out.put("kind", new Json.Str(subject.kind().token()));
        out.put("id", new Json.Str(subject.id()));
        return new Json.Obj(out);
    }

    private static Json.Value view(SavedView view) {
        Map<String, Json.Value> out = new LinkedHashMap<>();
        if (view.wholeSky()) {
            out.put("whole_sky", new Json.Bool(true));
        } else {
            out.put("ra", Json.Num.of(view.raDegrees()));
            out.put("dec", Json.Num.of(view.decDegrees()));
            out.put("field", Json.Num.of(view.fieldWidthDegrees()));
        }
        return new Json.Obj(out);
    }

    private static Json.Value place(Place place) {
        Map<String, Json.Value> out = new LinkedHashMap<>();
        out.put("latitude", Json.Num.of(place.latitudeDegrees()));
        out.put("longitude", Json.Num.of(place.eastLongitudeDegrees()));
        return new Json.Obj(out);
    }

    private Json.Value capabilities() {
        return new Json.Obj(Map.of("tools", new Json.Obj(Map.of())));
    }

    private Json.Value serverInfo() {
        Map<String, Json.Value> out = new LinkedHashMap<>();
        out.put("name", new Json.Str("juranometria-bookmarks"));
        out.put("title", new Json.Str("JUranometria bookmarks"));
        out.put("version", new Json.Str(version));
        return new Json.Obj(out);
    }

    private String result(Json.Value id, Map<String, Json.Value> result) {
        if (!legacy) {
            Map<String, Json.Value> whole = new LinkedHashMap<>();
            whole.put("resultType", new Json.Str("complete"));
            whole.putAll(result);
            whole.put("_meta", new Json.Obj(Map.of(META_SERVER, serverInfo())));
            result = whole;
        }
        Map<String, Json.Value> out = new LinkedHashMap<>();
        out.put("jsonrpc", new Json.Str("2.0"));
        out.put("id", id);
        out.put("result", new Json.Obj(result));
        return compact(new Json.Obj(out));
    }

    private static String error(Json.Value id, int code, String message, Json.Value data) {
        Map<String, Json.Value> error = new LinkedHashMap<>();
        error.put("code", new Json.Num(Integer.toString(code)));
        error.put("message", new Json.Str(message));
        if (data != null) {
            error.put("data", data);
        }
        Map<String, Json.Value> out = new LinkedHashMap<>();
        out.put("jsonrpc", new Json.Str("2.0"));
        out.put("id", id);
        out.put("error", new Json.Obj(error));
        return compact(new Json.Obj(out));
    }

    /** A value on one line: the transport's messages hold no newline. */
    static String compact(Json.Value value) {
        StringBuilder out = new StringBuilder();
        compact(value, out);
        return out.toString();
    }

    private static void compact(Json.Value value, StringBuilder out) {
        switch (value) {
            case Json.Obj o -> {
                out.append('{');
                boolean first = true;
                for (Map.Entry<String, Json.Value> e : o.members().entrySet()) {
                    if (!first) {
                        out.append(',');
                    }
                    first = false;
                    string(e.getKey(), out);
                    out.append(':');
                    compact(e.getValue(), out);
                }
                out.append('}');
            }
            case Json.Arr a -> {
                out.append('[');
                for (int i = 0; i < a.items().size(); i++) {
                    if (i > 0) {
                        out.append(',');
                    }
                    compact(a.items().get(i), out);
                }
                out.append(']');
            }
            case Json.Str s -> string(s.value(), out);
            case Json.Num n -> out.append(n.lexeme());
            case Json.Bool b -> out.append(b.value());
            case Json.Null n -> out.append("null");
        }
    }

    private static void string(String text, StringBuilder out) {
        out.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    // Control characters, and the two separators some
                    // readers take for line ends, are written escaped.
                    if (c < 0x20 || c == 0x2028 || c == 0x2029) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        out.append('"');
    }
}
