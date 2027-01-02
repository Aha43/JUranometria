package juranometria.mcp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import juranometria.bookmark.DocumentBookmarkLibrary;
import juranometria.bookmark.Json;
import juranometria.bookmark.integration.BookmarkOperations;
import juranometria.bookmark.integration.BookmarkOperations.Answer;
import juranometria.bookmark.integration.IntegrationState;
import juranometria.bookmark.integration.IntegrationStore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The adapter (#781; docs/decisions/bookmark-integration.md, section
 * 10): lines in, lines out, over a real library in a temporary folder
 * and the atlas's own catalogue. The rules about bookmarks are tested
 * in BookmarkOperationsTest; here it is the protocol, the translation
 * and the words a client is given.
 */
class McpServerTest {

    private static final String META = "\"_meta\":{\"io.modelcontextprotocol/protocolVersion\":"
            + "\"2026-07-28\",\"io.modelcontextprotocol/clientCapabilities\":{}}";

    @TempDir
    Path folder;

    private McpServer server;
    private int next = 1;

    @BeforeEach
    void start() throws IOException {
        IntegrationStore.inFolder(folder).write(IntegrationState.initial().withEnabled(true));
        restart();
    }

    private void restart() {
        BookmarkOperations operations = new BookmarkOperations(
                DocumentBookmarkLibrary.open(folder, "7.6.0-test"), IntegrationStore.inFolder(folder),
                McpMain::search, Clock.systemUTC(), "7.6.0-test");
        server = new McpServer(operations, "7.6.0-test");
    }

    private Json.Obj send(String method, String params) throws Exception {
        String line = server.handle("{\"jsonrpc\":\"2.0\",\"id\":" + next++ + ",\"method\":\"" + method
                + "\",\"params\":{" + params + "}}").orElseThrow();
        assertFalse(line.contains("\n"), "one message, one line");
        return (Json.Obj) Json.parse(line);
    }

    private static Json.Obj in(Json.Obj from, String name) {
        return (Json.Obj) from.members().get(name);
    }

    private static String text(Json.Obj from, String name) {
        return ((Json.Str) from.members().get(name)).value();
    }

    /** A tool's answer in the 2026-07-28 form: its structured content, or its refusal. */
    private Json.Obj call(String tool, String arguments) throws Exception {
        return in(send("tools/call", "\"name\":\"" + tool + "\",\"arguments\":{" + arguments + "},"
                + META), "result");
    }

    private static String refusal(Json.Obj result) {
        assertEquals(new Json.Bool(true), result.members().get("isError"));
        return text((Json.Obj) ((Json.Arr) result.members().get("content")).items().get(0), "text");
    }

    // ------------------------------------------------------- the protocol

    @Test
    void aClientOfTheCurrentRevisionIsAnsweredWithoutAHandshake() throws Exception {
        Json.Obj discovered = in(send("server/discover", META), "result");
        assertEquals("complete", text(discovered, "resultType"));
        assertEquals(new Json.Arr(List.of(new Json.Str("2026-07-28"))),
                discovered.members().get("supportedVersions"));
        assertEquals(new Json.Obj(Map.of()), in(discovered, "capabilities").members().get("tools"));
        assertEquals("private", text(discovered, "cacheScope"));
        assertEquals("juranometria-bookmarks", text(in(in(discovered, "_meta"),
                "io.modelcontextprotocol/serverInfo"), "name"));

        Json.Arr tools = (Json.Arr) in(send("tools/list", META), "result").members().get("tools");
        assertEquals(List.of("library_status", "library_read", "atlas_lookup", "task_list",
                "task_open", "task_put"), tools.items().stream().map(t -> text((Json.Obj) t, "name"))
                .toList());
        for (Json.Value tool : tools.items()) {
            assertEquals("object", text(in((Json.Obj) tool, "inputSchema"), "type"));
            assertEquals(new Json.Bool(false),
                    in((Json.Obj) tool, "annotations").members().get("destructiveHint"),
                    "no tool deletes");
        }
    }

    @Test
    void aRequestWithoutItsVersionOrWithAnotherIsRefusedByTheProtocolsOwnCodes() throws Exception {
        assertEquals(new Json.Num("-32602"), in(send("tools/list", ""), "error").members().get("code"));
        Json.Obj other = in(send("tools/list", "\"_meta\":{\"io.modelcontextprotocol/protocolVersion\":"
                + "\"1900-01-01\"}"), "error");
        assertEquals(new Json.Num("-32022"), other.members().get("code"));
        assertEquals("1900-01-01", text(in(other, "data"), "requested"));
        assertEquals(new Json.Num("-32601"),
                in(send("resources/list", META), "error").members().get("code"));
        assertEquals(new Json.Num("-32602"), in(send("tools/call", "\"name\":\"library_delete\","
                + META), "error").members().get("code"), "there is no such tool");
        assertEquals(new Json.Num("-32700"), in((Json.Obj) Json.parse(server.handle("{ not json")
                .orElseThrow()), "error").members().get("code"));
        assertEquals(new Json.Num("-32600"), in((Json.Obj) Json.parse(server.handle("[]")
                .orElseThrow()), "error").members().get("code"));
    }

    @Test
    void anEarlierClientOpensWithInitializeAndThenSendsNoVersion() throws Exception {
        Json.Obj opened = in(send("initialize", "\"protocolVersion\":\"2025-06-18\",\"capabilities\":{},"
                + "\"clientInfo\":{\"name\":\"t\",\"version\":\"1\"}"), "result");
        assertEquals("2025-06-18", text(opened, "protocolVersion"), "a version it knows, the same back");
        assertEquals("7.6.0-test", text(in(opened, "serverInfo"), "version"));
        assertTrue(text(opened, "instructions").contains("review folder"));
        assertFalse(opened.members().containsKey("resultType"));
        assertEquals(Optional.empty(), server.handle(
                "{\"jsonrpc\":\"2.0\",\"method\":\"notifications/initialized\"}"),
                "a notification is not answered");
        assertEquals(new Json.Obj(Map.of()), send("ping", "").members().get("result"));
        assertEquals(6, ((Json.Arr) in(send("tools/list", ""), "result").members().get("tools"))
                .items().size());

        restart();
        assertEquals("2025-11-25", text(in(send("initialize", "\"protocolVersion\":\"2031-01-01\""),
                "result"), "protocolVersion"), "one it does not know: the newest of its own");
    }

    // ------------------------------------------------------------ the tools

    @Test
    void anImportThroughTheToolsAndItsRetryAfterARestart() throws Exception {
        Json.Obj status = in(call("library_status", ""), "structuredContent");
        assertEquals("on", text(status, "integration"));
        assertEquals("task", text(status, "reading"));

        Json.Obj m33 = in(in(call("atlas_lookup", "\"query\":\"M 33\""), "structuredContent"), "match");
        assertEquals("NGC 598", text(in(m33, "subject"), "id"));

        Json.Obj opened = in(call("task_open", "\"key\":\"captures/2026-12-29\","
                + "\"title\":\"Captures 2026-12-29\""), "structuredContent");
        assertEquals("made", text(opened, "state"));
        assertEquals("Captures 2026-12-29 \u00b7 review", text(opened, "folder"));
        String put = "\"task\":\"" + text(opened, "task") + "\",\"items\":[{\"key\":\"2026-12-29/M33\","
                + "\"kind\":\"observation\",\"title\":\"M 33\",\"subject\":{\"kind\":\"deep-sky\","
                + "\"id\":\"NGC 598\"},\"view\":{\"ra\":23.462,\"dec\":30.6602,\"field\":1.5},"
                + "\"time\":\"2026-12-29T19:42:10Z\",\"place\":{\"latitude\":59.91,\"longitude\":10.75},"
                + "\"note\":\"40 \u00d7 120 s\\nL filter\"}]";
        Json.Obj first = call("task_put", put);
        Json.Obj result = (Json.Obj) ((Json.Arr) in(first, "structuredContent").members()
                .get("results")).items().get(0);
        assertEquals("created", text(result, "outcome"));
        assertEquals(List.of(new Json.Str("field 1.5\u00b0 stored as 2\u00b0")),
                ((Json.Arr) result.members().get("notes")).items());
        // The text a client without structured content reads is the same answer.
        assertEquals(in(first, "structuredContent"), Json.parse(text((Json.Obj) ((Json.Arr) first
                .members().get("content")).items().get(0), "text")));

        restart();
        String document = Files.readString(folder.resolve("bookmarks.json"));
        Json.Obj again = in(call("task_open", "\"key\":\"captures/2026-12-29\",\"title\":\"x\""),
                "structuredContent");
        assertEquals("found", text(again, "state"));
        assertEquals(new Json.Num("1"), in(in(call("task_put", put), "structuredContent"), "summary")
                .members().get("unchanged"));
        assertEquals(document, Files.readString(folder.resolve("bookmarks.json")));

        Json.Arr read = (Json.Arr) in(call("library_read", ""), "structuredContent").members()
                .get("entries");
        assertEquals(2, read.items().size());
        assertEquals("40 \u00d7 120 s\nL filter", text((Json.Obj) read.items().get(1), "note"));
        assertEquals(64, text((Json.Obj) read.items().get(1), "version").length(),
                "and its version, which is what replacing takes");
        assertEquals("2026-12-29/M33", text((Json.Obj) read.items().get(1), "key"),
                "a later session is told the key the entry was written under");
        assertFalse(((Json.Obj) read.items().get(0)).members().containsKey("key"));
        assertEquals("open", text((Json.Obj) ((Json.Arr) in(call("task_list", ""), "structuredContent")
                .members().get("tasks")).items().get(0), "state"));
    }

    @Test
    void aRefusalIsTheToolsAnswerInWordsAndNothingIsWritten() throws Exception {
        String task = text(in(call("task_open", "\"key\":\"t\",\"title\":\"T\""), "structuredContent"),
                "task");
        String document = Files.readString(folder.resolve("bookmarks.json"));
        assertTrue(refusal(call("task_put", "\"task\":\"" + task + "\",\"items\":[{\"key\":\"j\","
                + "\"kind\":\"bookmark\",\"title\":\"Jupiter\",\"subject\":{\"kind\":\"body\","
                + "\"id\":\"jupiter\"},\"view\":{\"ra\":1,\"dec\":1,\"field\":1}}]"))
                .contains("Solar System"));
        assertTrue(refusal(call("task_put", "\"task\":\"" + task + "\",\"items\":[{\"key\":\"k\","
                + "\"kind\":\"bookmark\",\"title\":\"x\",\"view\":{\"ra\":1,\"dec\":1,\"field\":1},"
                + "\"time\":\"tonight\"}]")).contains("instant in UTC"));
        assertTrue(refusal(call("task_put", "\"task\":\"" + task + "\"")).contains("items"));
        assertTrue(refusal(call("atlas_lookup", "")).contains("query is required"));
        assertTrue(refusal(call("task_put", "\"task\":\"" + task + "\",\"items\":[{\"key\":\"k\","
                + "\"kind\":\"bookmark\",\"title\":\"x\",\"view\":{\"ra\":1,\"dec\":1,\"field\":1},"
                + "\"replace\":true}]")).contains("replace_version"),
                "a bare yes to replacing is not taken: it is of a version that was read");
        assertEquals(document, Files.readString(folder.resolve("bookmarks.json")));

        IntegrationStore store = IntegrationStore.inFolder(folder);
        store.write(store.read().withEnabled(false));
        assertTrue(refusal(call("library_read", "")).contains("The integration is off"));
        Json.Obj off = in(call("library_status", ""), "structuredContent");
        assertEquals("off", text(off, "integration"));
        assertTrue(text(off, "how_to_turn_on").contains("Integration"));
    }

    // ----------------------------------------------- the atlas's own search

    @Test
    void theAtlasAnswersExactlyOnlyForADesignationAndJupiterIsNoNebula() throws Exception {
        BookmarkOperations operations = new BookmarkOperations(
                DocumentBookmarkLibrary.open(folder, "t"), IntegrationStore.inFolder(folder),
                McpMain::search, Clock.systemUTC(), "t");
        for (String designation : List.of("M 33", "m33", "NGC 598", "M 81", "NGC 3242", "Sirius")) {
            assertEquals(Answer.EXACT, operations.lookup(designation).answer(), designation);
        }
        assertEquals("NGC 598", operations.lookup("Messier 33").candidates().get(0).subject().id());
        assertEquals(Answer.EXACT, operations.lookup("Messier 33").answer());
        assertEquals(Answer.NONE, operations.lookup("Jupiter").answer());
        assertTrue(McpMain.search("Jupiter").stream().anyMatch(c -> c.subject().id().equals("NGC 3242")),
                "the search itself does find the nebula by that word: the operations must not");
        BookmarkOperations.Lookup ghost = operations.lookup("Jupiter's Ghost");
        assertEquals(Answer.UNCERTAIN, ghost.answer());
        assertEquals(Answer.UNCERTAIN, operations.lookup("Andromeda").answer());
    }
}
