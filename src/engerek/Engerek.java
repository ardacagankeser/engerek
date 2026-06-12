package engerek;

import java.awt.Desktop;
import java.net.URI;

import engerek.ui.WebServer;

/**
 * Main entry point for the Engerek programming language.
 * Engerek is a Turkish-syntax educational programming language.
 *
 * Starts the browser-based IDE (a small JDK-only HTTP server) and opens it in
 * the default browser. Optional first argument: port (default 8080).
 */
public class Engerek {

    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) throws Exception {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
                // fall back to default
            }
        }

        WebServer server = new WebServer(port);
        int actualPort = server.start();
        String url = "http://localhost:" + actualPort + "/";

        System.out.println("=================================================");
        System.out.println("  🐍 Engerek IDE çalışıyor");
        System.out.println("  Tarayıcıda açın: " + url);
        System.out.println("  Durdurmak için: Ctrl + C");
        System.out.println("=================================================");

        openBrowser(url);
    }

    private static void openBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (Exception e) {
            System.out.println("Tarayıcı otomatik açılamadı, lütfen elle açın: " + url);
        }
    }

}
