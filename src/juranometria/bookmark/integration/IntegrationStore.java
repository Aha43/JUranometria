package juranometria.bookmark.integration;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import juranometria.bookmark.Json;

/**
 * Where {@link IntegrationState} is kept. The application reads and sets
 * the owner's switch through it; the operations read and write it only
 * while they hold the library's lock.
 */
public interface IntegrationStore {

    /** The state now; {@link IntegrationState#initial()} if none was ever kept. */
    IntegrationState read() throws IOException;

    /** Keeps the state, whole, or fails leaving the previous one. */
    void write(IntegrationState state) throws IOException;

    /** A store in memory, for tests and for a library that is not a document. */
    static IntegrationStore inMemory() {
        return new IntegrationStore() {
            private IntegrationState held = IntegrationState.initial();

            @Override
            public IntegrationState read() {
                return held;
            }

            @Override
            public void write(IntegrationState state) {
                held = state;
            }
        };
    }

    /**
     * The file {@code bookmarks-integration.json} in the library's folder
     * (section 8). It is the integration's own and not part of the
     * bookmark format. A file that is missing is the initial state, which
     * is off. A file that cannot be understood is an error and never
     * read as "on": every operation is then refused.
     */
    static IntegrationStore inFolder(Path folder) {
        return new InFolder(folder);
    }

    /** The file-backed store. */
    final class InFolder implements IntegrationStore {

        static final String FILE = "bookmarks-integration.json";
        static final String FORMAT = "juranometria-bookmark-integration";
        static final int VERSION = 1;

        private final Path folder;

        InFolder(Path folder) {
            this.folder = folder;
        }

        @Override
        public IntegrationState read() throws IOException {
            Path file = folder.resolve(FILE);
            if (!Files.exists(file)) {
                return IntegrationState.initial();
            }
            try {
                return parse(Json.parse(Files.readString(file, StandardCharsets.UTF_8)));
            } catch (Json.Malformed | RuntimeException notOurs) {
                throw new IOException("the integration file cannot be read (" + notOurs.getMessage()
                        + "); nothing was changed. Turn the integration off and on again in"
                        + " JUranometria to start it afresh.", notOurs);
            }
        }

        @Override
        public void write(IntegrationState state) throws IOException {
            Files.createDirectories(folder);
            Path part = folder.resolve(FILE + ".part-" + UUID.randomUUID());
            try {
                Files.writeString(part, Json.write(json(state)), StandardCharsets.UTF_8);
                Files.move(part, folder.resolve(FILE), StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } finally {
                Files.deleteIfExists(part);
            }
        }

        private static Json.Value json(IntegrationState state) {
            Map<String, Json.Value> m = new LinkedHashMap<>();
            m.put("format", new Json.Str(FORMAT));
            m.put("version", Json.Num.of(VERSION));
            m.put("enabled", new Json.Bool(state.enabled()));
            m.put("reading", new Json.Str(state.reading().token()));
            Map<String, Json.Value> tasks = new LinkedHashMap<>();
            state.tasks().forEach((id, task) -> {
                Map<String, Json.Value> t = new LinkedHashMap<>();
                t.put("key", new Json.Str(task.key()));
                t.put("title", new Json.Str(task.title()));
                t.put("made", new Json.Str(task.made().toString()));
                t.put("generation", Json.Num.of(task.generation()));
                t.put("items", items(task.items()));
                tasks.put(id, new Json.Obj(t));
            });
            m.put("tasks", new Json.Obj(tasks));
            if (state.pending().isPresent()) {
                Map<String, Json.Value> p = new LinkedHashMap<>();
                p.put("task", new Json.Str(state.pending().get().task()));
                p.put("items", items(state.pending().get().items()));
                m.put("pending", new Json.Obj(p));
            }
            return new Json.Obj(m);
        }

        private static Json.Value items(Map<String, IntegrationState.Item> items) {
            Map<String, Json.Value> out = new LinkedHashMap<>();
            items.forEach((key, item) -> {
                Map<String, Json.Value> i = new LinkedHashMap<>();
                i.put("id", new Json.Str(item.id()));
                i.put("wrote", new Json.Str(item.wrote()));
                out.put(key, new Json.Obj(i));
            });
            return new Json.Obj(out);
        }

        private static IntegrationState parse(Json.Value value) {
            Map<String, Json.Value> m = members(value);
            if (!FORMAT.equals(text(m, "format"))) {
                throw new IllegalArgumentException("it is not an integration file");
            }
            int version = (int) Double.parseDouble(((Json.Num) m.get("version")).lexeme());
            if (version != VERSION) {
                throw new IllegalArgumentException("it is version " + version + ", and this JUranometria"
                        + " knows version " + VERSION);
            }
            boolean enabled = ((Json.Bool) m.get("enabled")).value();
            IntegrationState.Reading reading = IntegrationState.Reading.of(text(m, "reading"))
                    .orElseThrow(() -> new IllegalArgumentException("an unknown reading level"));
            Map<String, IntegrationState.Task> tasks = new LinkedHashMap<>();
            members(m.get("tasks")).forEach((id, t) -> {
                Map<String, Json.Value> tm = members(t);
                tasks.put(id, new IntegrationState.Task(text(tm, "key"), text(tm, "title"),
                        Instant.parse(text(tm, "made")),
                        (int) Double.parseDouble(((Json.Num) tm.get("generation")).lexeme()),
                        parseItems(tm.get("items"))));
            });
            Optional<IntegrationState.Pending> pending = Optional.empty();
            if (m.get("pending") instanceof Json.Obj p) {
                pending = Optional.of(new IntegrationState.Pending(text(p.members(), "task"),
                        parseItems(p.members().get("items"))));
            }
            return new IntegrationState(enabled, reading, tasks, pending);
        }

        private static Map<String, IntegrationState.Item> parseItems(Json.Value value) {
            Map<String, IntegrationState.Item> items = new LinkedHashMap<>();
            members(value).forEach((key, i) -> items.put(key,
                    new IntegrationState.Item(text(members(i), "id"), text(members(i), "wrote"))));
            return items;
        }

        private static Map<String, Json.Value> members(Json.Value value) {
            if (value instanceof Json.Obj o) {
                return o.members();
            }
            throw new IllegalArgumentException("an object was expected");
        }

        private static String text(Map<String, Json.Value> m, String key) {
            if (m.get(key) instanceof Json.Str s) {
                return s.value();
            }
            throw new IllegalArgumentException("no text for " + key);
        }
    }
}
