package juranometria.mcp;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import juranometria.bookmark.Json;

/**
 * The six tools as a client is told of them: names, what each is for,
 * and the arguments it takes. The words are for the model that reads
 * them; the rules they describe are the operations' own.
 */
final class Tools {

    static final Set<String> NAMES = Set.of("library_status", "library_read", "atlas_lookup",
            "task_list", "task_open", "task_put");

    private Tools() {
    }

    static Json.Value list() {
        return new Json.Arr(List.of(
                tool("library_status", "Library status", true,
                        "Whether the owner has turned the bookmark integration on, whether the"
                                + " library can be used, and how much it holds. Call this first."
                                + " If the integration is off, tell the owner how to turn it on;"
                                + " nothing else will work until they do.",
                        schema(Map.of(), List.of())),
                tool("library_read", "Read the library", true,
                        "The folders and bookmarks of the library, or of one folder. Everywhere:"
                                + " identities, titles and kinds, enough to find a place. Notes,"
                                + " places, times, views and field values are returned only inside"
                                + " review folders, unless the owner has allowed the whole library"
                                + " to be read. An entry a task wrote, still in its review folder,"
                                + " also has its key and its version: use the key with task_put to"
                                + " change it, also in a later session; the version is what"
                                + " replace_version takes. What is returned enters this conversation.",
                        schema(Map.of("folder", string("A folder's id; leave out for the whole"
                                + " library.")), List.of())),
                tool("atlas_lookup", "Look up an object", true,
                        "Resolves a designation or name to the atlas's identity and position."
                                + " answer is exact (one match, safe to use as a subject), uncertain"
                                + " (candidates found by name: ask the owner which, never choose)"
                                + " or none. Solar System bodies are not looked up.",
                        schema(Map.of("query", string("A designation such as M 33 or NGC 598, or"
                                + " a name.")), List.of("query"))),
                tool("task_list", "List review folders", true,
                        "The review folders made so far: each task's key, where its folder is"
                                + " now, and whether the task is open or over.",
                        schema(Map.of(), List.of())),
                tool("task_open", "Open a review folder", false,
                        "Finds or makes the review folder for a task. The same key always gives"
                                + " the same folder, also after a restart, and wherever the owner"
                                + " has moved or renamed it. If the owner deleted the folder the"
                                + " task is over; start_over makes a new one and is set only when"
                                + " the owner asks.",
                        schema(orderedOf(
                                "key", string("Your stable name for the task, the same every time,"
                                        + " for example captures/2026-12-29."),
                                "title", string("A title for the folder; \" \u00b7 review\" is"
                                        + " added."),
                                "start_over", bool("Make a new folder for a task that is over."
                                        + " Only on the owner's word.")), List.of("key", "title"))),
                tool("task_put", "Write entries for review", false,
                        "Creates or updates entries inside a task's review folder: all of the"
                                + " call, or none of it. Safe to repeat with the same keys: an"
                                + " entry already as given is unchanged, and one the owner edited,"
                                + " moved out or deleted is reported and left alone. Never"
                                + " deletes. At most 200 items a call.",
                        schema(orderedOf(
                                "task", string("The task id from task_open."),
                                "items", items()), List.of("task", "items")))));
    }

    private static Json.Value items() {
        Map<String, Json.Value> subject = new LinkedHashMap<>();
        subject.put("type", new Json.Str("object"));
        subject.put("description", new Json.Str("An identity from an exact atlas_lookup answer."));
        subject.put("properties", new Json.Obj(orderedOf(
                "kind", oneOf("star", "deep-sky"),
                "id", string("The identity, for example NGC 598."))));
        subject.put("required", strings(List.of("kind", "id")));

        Map<String, Json.Value> view = new LinkedHashMap<>();
        view.put("type", new Json.Str("object"));
        view.put("description", new Json.Str("The centre, in degrees (J2000), and the field width"
                + " wanted in degrees; the field is stored as the next width the atlas draws."));
        view.put("properties", new Json.Obj(orderedOf("ra", number("Right ascension, 0 to 360."),
                "dec", number("Declination, -90 to 90."), "field", number("Field width."))));
        view.put("required", strings(List.of("ra", "dec", "field")));

        Map<String, Json.Value> place = new LinkedHashMap<>();
        place.put("type", new Json.Str("object"));
        place.put("properties", new Json.Obj(orderedOf("latitude", number("Degrees, north"
                + " positive."), "longitude", number("Degrees, east positive."))));
        place.put("required", strings(List.of("latitude", "longitude")));

        Map<String, Json.Value> values = new LinkedHashMap<>();
        values.put("type", new Json.Str("object"));
        values.put("description", new Json.Str("Text for fields the folder already has, by field"
                + " name. Fields are defined by the owner in JUranometria."));
        values.put("additionalProperties", new Json.Obj(Map.of("type", new Json.Str("string"))));

        Map<String, Json.Value> item = new LinkedHashMap<>();
        item.put("type", new Json.Str("object"));
        item.put("properties", new Json.Obj(orderedOf(
                "key", string("Your stable name for this entry within the task, the same on every"
                        + " retry, for example 2026-12-29/M33. For an entry that exists, the key"
                        + " library_read shows for it; never guess one."),
                "kind", oneOf("folder", "bookmark", "observation", "object"),
                "in", string("The key of the folder it goes in, or for an object the key of its"
                        + " observation. Leave out for the review folder itself."),
                "title", string("The entry's title."),
                "subject", new Json.Obj(subject),
                "view", new Json.Obj(view),
                "whole_sky", bool("The whole sky at the entry's time and place, instead of a"
                        + " view."),
                "time", string("An instant in UTC, like 2026-12-29T19:42:10Z. An observation's"
                        + " time; for a bookmark, an event time, only when the owner gave one."
                        + " A planned target has none."),
                "place", new Json.Obj(place),
                "note", string("Free text; planning constraints such as \"after 21:00\" go"
                        + " here."),
                "values", new Json.Obj(values),
                "replace_version", string("To replace an entry the owner edited: its version, as"
                        + " library_read gives it now. Only when the owner asked for the change:"
                        + " read the entry, send that version, and tell the owner what of theirs"
                        + " was replaced. If the entry has changed again since, nothing is"
                        + " replaced."),
                "make_again", bool("Make again an entry the owner deleted. Only on the owner's"
                        + " word."))));
        item.put("required", strings(List.of("key", "kind", "title")));

        Map<String, Json.Value> list = new LinkedHashMap<>();
        list.put("type", new Json.Str("array"));
        list.put("description", new Json.Str("A folder holds bookmarks and folders. An observation"
                + " is a bookmark with a time and a place, and may hold objects. Give an entry"
                + " before the entries that go in it."));
        list.put("maxItems", new Json.Num("200"));
        list.put("items", new Json.Obj(item));
        return new Json.Obj(list);
    }

    private static Json.Value tool(String name, String title, boolean readOnly, String description,
                                   Json.Value schema) {
        Map<String, Json.Value> annotations = new LinkedHashMap<>();
        annotations.put("readOnlyHint", new Json.Bool(readOnly));
        annotations.put("destructiveHint", new Json.Bool(false));
        annotations.put("idempotentHint", new Json.Bool(true));
        annotations.put("openWorldHint", new Json.Bool(false));
        Map<String, Json.Value> out = new LinkedHashMap<>();
        out.put("name", new Json.Str(name));
        out.put("title", new Json.Str(title));
        out.put("description", new Json.Str(description));
        out.put("inputSchema", schema);
        out.put("annotations", new Json.Obj(annotations));
        return new Json.Obj(out);
    }

    private static Json.Value schema(Map<String, Json.Value> properties, List<String> required) {
        Map<String, Json.Value> out = new LinkedHashMap<>();
        out.put("type", new Json.Str("object"));
        out.put("properties", new Json.Obj(properties));
        if (!required.isEmpty()) {
            out.put("required", strings(required));
        }
        return new Json.Obj(out);
    }

    private static Map<String, Json.Value> orderedOf(Object... pairs) {
        Map<String, Json.Value> out = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            out.put((String) pairs[i], (Json.Value) pairs[i + 1]);
        }
        return out;
    }

    private static Json.Value strings(List<String> values) {
        return new Json.Arr(values.stream().map(v -> (Json.Value) new Json.Str(v)).toList());
    }

    private static Json.Value typed(String type, String description) {
        Map<String, Json.Value> out = new LinkedHashMap<>();
        out.put("type", new Json.Str(type));
        out.put("description", new Json.Str(description));
        return new Json.Obj(out);
    }

    private static Json.Value string(String description) {
        return typed("string", description);
    }

    private static Json.Value number(String description) {
        return typed("number", description);
    }

    private static Json.Value bool(String description) {
        return typed("boolean", description);
    }

    private static Json.Value oneOf(String... values) {
        Map<String, Json.Value> out = new LinkedHashMap<>();
        out.put("type", new Json.Str("string"));
        out.put("enum", strings(List.of(values)));
        return new Json.Obj(out);
    }
}
