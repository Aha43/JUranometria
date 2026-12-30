package juranometria.bookmark.integration;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * What the integration keeps beside the library (#783;
 * docs/decisions/bookmark-integration.md, section 8): the owner's switch,
 * how much may be read, and for every task the versions it last wrote.
 *
 * <p>None of it is bookmark content. A version is a checksum; the only
 * text is a task's key and the title its folder was first given. The
 * library file never refers to this, and an export never includes it.
 *
 * @param enabled whether the owner has turned the integration on; off
 *     until then
 * @param reading how much of the library a caller may read
 * @param tasks every task made, by its review folder's identity
 * @param pending a call that had begun saving when this was written
 */
public record IntegrationState(boolean enabled, Reading reading, Map<String, Task> tasks,
                               Optional<Pending> pending) {

    /** How much of the library the integration returns. */
    public enum Reading {
        /** Detail only inside review folders; navigation elsewhere. */
        TASK("task"),
        /** Notes, places and field values for the whole library: the owner's explicit choice. */
        LIBRARY("library");

        private final String token;

        Reading(String token) {
            this.token = token;
        }

        public String token() {
            return token;
        }

        static Optional<Reading> of(String token) {
            for (Reading r : values()) {
                if (r.token.equals(token)) {
                    return Optional.of(r);
                }
            }
            return Optional.empty();
        }
    }

    /**
     * One task: its review folder is the map's key.
     *
     * @param key the caller's own name for the task
     * @param title the title the folder was made with; the owner may have renamed it since
     * @param made when
     * @param generation how many folders this key has had; a task begun
     *     again after its folder was deleted has the next one
     * @param items what was written, by the caller's key for each
     */
    public record Task(String key, String title, Instant made, int generation, Map<String, Item> items) {
        public Task {
            items = Collections.unmodifiableMap(new LinkedHashMap<>(items));
        }

        Task with(Map<String, Item> next) {
            return new Task(key, title, made, generation, next);
        }
    }

    /**
     * One entry the integration wrote.
     *
     * @param id the entry's identity in the library
     * @param wrote the entry's version as last written; empty for an entry
     *     of a call that was interrupted and cannot be shown to have saved
     */
    public record Item(String id, String wrote) {
        public boolean interrupted() {
            return wrote.isEmpty();
        }
    }

    /**
     * A call that had begun: the entries it was about to save, and the
     * version each would have.
     */
    public record Pending(String task, Map<String, Item> items) {
        public Pending {
            items = Collections.unmodifiableMap(new LinkedHashMap<>(items));
        }
    }

    public IntegrationState {
        tasks = Collections.unmodifiableMap(new LinkedHashMap<>(tasks));
    }

    /** As it is before the owner has done anything: off, with nothing made. */
    public static IntegrationState initial() {
        return new IntegrationState(false, Reading.TASK, Map.of(), Optional.empty());
    }

    public IntegrationState withEnabled(boolean on) {
        return new IntegrationState(on, reading, tasks, pending);
    }

    public IntegrationState withReading(Reading next) {
        return new IntegrationState(enabled, next, tasks, pending);
    }

    IntegrationState withTask(String folderId, Task task) {
        Map<String, Task> next = new LinkedHashMap<>(tasks);
        next.put(folderId, task);
        return new IntegrationState(enabled, reading, next, pending);
    }

    IntegrationState withPending(Optional<Pending> next) {
        return new IntegrationState(enabled, reading, tasks, next);
    }
}
