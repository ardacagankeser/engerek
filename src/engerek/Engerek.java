package engerek;

import java.awt.Desktop;
import java.net.URI;

import engerek.ui.WebServer;

/**
 * Main entry point for the Engerek programming language.
 * Engerek is a Turkish-syntax educational programming language.
 *
 * Starts the browser-based IDE (a small JDK-only HTTP server) and opens it in
 * the default browser when enabled. Optional first argument: port.
 */
public class Engerek {

    private static final int DEFAULT_PORT = 8080;
    private static final String ENV_PORT = "PORT";
    private static final String ENV_HOST = "ENGEREK_HOST";
    private static final String ENV_OPEN_BROWSER = "ENGEREK_OPEN_BROWSER";

    public static void main(String[] args) throws Exception {
        int port = resolvePort(args);
        String host = getenvOrDefault(ENV_HOST, WebServer.DEFAULT_HOST);
        boolean openBrowser = Boolean.parseBoolean(getenvOrDefault(ENV_OPEN_BROWSER, "true"));

        WebServer server = new WebServer(host, port);
        int actualPort = server.start();
        String displayHost = host.equals("0.0.0.0") ? "localhost" : host;
        String url = "http://" + displayHost + ":" + actualPort + "/";

        System.out.println("=================================================");
        System.out.println("  🐍 Engerek IDE çalışıyor");
        System.out.println("  Dinlenen adres: " + host + ":" + actualPort);
        System.out.println("  Tarayıcıda açın: " + url);
        System.out.println("  Durdurmak için: Ctrl + C");
        System.out.println("=================================================");

        if (openBrowser) {
            openBrowser(url);
        }
    }

    private static int resolvePort(String[] args) {
        if (args.length > 0) {
            Integer port = parsePort(args[0]);
            if (port != null) {
                return port;
            }
        }

        Integer envPort = parsePort(System.getenv(ENV_PORT));
        return (envPort != null) ? envPort : DEFAULT_PORT;
    }

    private static Integer parsePort(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            int port = Integer.parseInt(value);
            if (port > 0 && port <= 65535) {
                return port;
            }
        } catch (NumberFormatException ignored) {
            // fall through
        }
        return null;
    }

    private static String getenvOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? fallback : value;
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
