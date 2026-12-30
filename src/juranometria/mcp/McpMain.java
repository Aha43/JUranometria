package juranometria.mcp;

import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import juranometria.app.AppInfo;
import juranometria.app.Atlas;
import juranometria.bookmark.BookmarkFolder;
import juranometria.bookmark.DocumentBookmarkLibrary;
import juranometria.bookmark.Subject;
import juranometria.bookmark.integration.BookmarkOperations;
import juranometria.bookmark.integration.IntegrationStore;
import juranometria.search.SearchResult;

/**
 * The local adapter (#781): the bookmark operations over standard input
 * and output, started by an MCP client as the launcher
 * {@code juranometria-mcp}. It opens the same library folder as the
 * application, through the same service, and opens no window, no socket
 * and no other process. It ends when its input ends.
 *
 * <p>Standard output carries protocol messages only; anything else this
 * process might print goes to standard error.
 */
public final class McpMain {

    private McpMain() {
    }

    public static void main(String[] args) throws IOException {
        PrintStream protocol = new PrintStream(new FileOutputStream(FileDescriptor.out), false,
                StandardCharsets.UTF_8);
        System.setOut(System.err);
        Path folder = BookmarkFolder.current();
        McpServer server = new McpServer(new BookmarkOperations(
                DocumentBookmarkLibrary.open(folder, AppInfo.version()), IntegrationStore.inFolder(folder),
                McpMain::search, Clock.systemUTC(), AppInfo.version()), AppInfo.version());
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        for (String line = in.readLine(); line != null; line = in.readLine()) {
            if (line.isBlank()) {
                continue;
            }
            Optional<String> answer = server.handle(line);
            if (answer.isPresent()) {
                protocol.print(answer.get());
                protocol.print('\n');
                protocol.flush();
            }
        }
    }

    /** The atlas's own search, as candidates: its designations are its identity and its label's. */
    static List<BookmarkOperations.Candidate> search(String query) {
        List<BookmarkOperations.Candidate> out = new ArrayList<>();
        for (SearchResult found : Atlas.search().search(query)) {
            if (found.kind() == SearchResult.Kind.COORDINATES) {
                continue;
            }
            List<String> designations = new ArrayList<>();
            designations.add(found.identity());
            for (String part : found.label().split(" \u00b7 ")) {
                // A star's label ends with its magnitude, which names nothing.
                if (!part.matches("V -?\\d+\\.\\d")) {
                    designations.add(part);
                }
            }
            out.add(new BookmarkOperations.Candidate(found.label(),
                    new Subject(found.kind() == SearchResult.Kind.STAR ? Subject.Kind.STAR
                            : Subject.Kind.DEEP_SKY, found.identity()),
                    found.position().raDegrees(), found.position().decDegrees(), designations,
                    found.regionTitle()));
        }
        return out;
    }
}
