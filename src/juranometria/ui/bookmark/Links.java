package juranometria.ui.bookmark;

import java.awt.Desktop;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import java.util.function.Consumer;

import javax.swing.SwingUtilities;

/**
 * Opening a bookmark's link (#753, ruled F-5): an {@code http} or
 * {@code https} address is handed to the system's browser when the reader
 * presses *Open Link*, and never otherwise. The atlas itself fetches
 * nothing.
 */
public interface Links {

    /** Whether this system lets the application open its browser. */
    boolean available();

    /**
     * Hands an address to the browser; reports on the event thread whether
     * the system took it.
     */
    void open(URI address, Consumer<Boolean> taken);

    /** The address a value names, if it is one that may be opened. */
    static Optional<URI> address(String value) {
        try {
            URI uri = new URI(value.strip());
            boolean web = "http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme());
            return web && uri.getHost() != null ? Optional.of(uri) : Optional.empty();
        } catch (URISyntaxException notAnAddress) {
            return Optional.empty();
        }
    }

    /** The system's own browser. */
    static Links system() {
        return new Links() {
            @Override
            public boolean available() {
                return Desktop.isDesktopSupported()
                        && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE);
            }

            @Override
            public void open(URI address, Consumer<Boolean> taken) {
                // Some desktops answer slowly; the window must not wait.
                Thread opening = new Thread(() -> {
                    boolean ok;
                    try {
                        Desktop.getDesktop().browse(address);
                        ok = true;
                    } catch (java.io.IOException | RuntimeException refused) {
                        ok = false;
                    }
                    boolean said = ok;
                    SwingUtilities.invokeLater(() -> taken.accept(said));
                }, "open-link");
                opening.setDaemon(true);
                opening.start();
            }
        };
    }
}
