package engerek.ui;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import engerek.SyntaxAnalyzer;
import engerek.ast.ProgramNode;
import engerek.interpreter.Interpreter;

/**
 * Lightweight HTTP server that powers the Engerek IDE.
 *
 * Uses only the JDK's built-in {@code com.sun.net.httpserver} — no external
 * dependencies, no native libraries. The browser provides the UI; this class
 * serves the page and exposes a {@code POST /calistir} endpoint that runs
 * Engerek source through the same pipeline used everywhere else
 * (lexer → parser → interpreter).
 */
public class WebServer {

    private final int port;
    private HttpServer server;

    /**
     * @param port TCP port to bind on (use 0 to pick a free ephemeral port,
     *             useful for tests).
     */
    public WebServer(int port) {
        this.port = port;
    }

    /**
     * Binds and starts the server.
     *
     * @return the actual port the server is listening on.
     */
    public int start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", this::handleIndex);
        server.createContext("/calistir", this::handleRun);
        server.setExecutor(null); // default executor
        server.start();
        return server.getAddress().getPort();
    }

    /** Stops the server. Safe to call even if not started. */
    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void handleIndex(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())
                || !(path.equals("/") || path.equals("/index.html"))) {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
            return;
        }
        byte[] body = readResource("index.html");
        send(exchange, 200, "text/html; charset=utf-8", body);
    }

    private void handleRun(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
            return;
        }
        String source = new String(readAll(exchange.getRequestBody()), StandardCharsets.UTF_8);
        String responseJson;
        try {
            SyntaxAnalyzer parser = SyntaxAnalyzer.fromSource(source);
            ProgramNode program = parser.parse();
            String output = new Interpreter().execute(program);
            responseJson = json(true, output);
        } catch (Exception e) {
            String message = (e.getMessage() != null) ? e.getMessage() : e.toString();
            responseJson = json(false, message);
        }
        send(exchange, 200, "application/json; charset=utf-8",
                responseJson.getBytes(StandardCharsets.UTF_8));
    }

    private byte[] readResource(String name) throws IOException {
        try (InputStream in = getClass().getResourceAsStream(name)) {
            if (in == null) {
                throw new IOException("Kaynak bulunamadı: " + name);
            }
            return readAll(in);
        }
    }

    private static byte[] readAll(InputStream in) throws IOException {
        return in.readAllBytes();
    }

    private static void send(HttpExchange exchange, int status, String contentType, byte[] body)
            throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }

    private static String json(boolean ok, String text) {
        return "{\"ok\":" + ok + ",\"cikti\":\"" + escapeJson(text) + "\"}";
    }

    private static String escapeJson(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}
