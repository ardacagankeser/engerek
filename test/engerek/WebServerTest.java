package engerek;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import engerek.ui.WebServer;

/**
 * Tests for the browser-based IDE backend (the {@link WebServer} HTTP endpoint).
 * Starts the server on an ephemeral port and exercises {@code POST /calistir}.
 */
public class WebServerTest {

    private String get(int port, String path) throws Exception {
        HttpURLConnection con =
                (HttpURLConnection) new URL("http://localhost:" + port + path).openConnection();
        con.setRequestMethod("GET");
        try (InputStream in = con.getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String post(int port, String body) throws Exception {
        HttpURLConnection con =
                (HttpURLConnection) new URL("http://localhost:" + port + "/calistir").openConnection();
        con.setRequestMethod("POST");
        con.setDoOutput(true);
        try (OutputStream os = con.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }
        try (InputStream in = con.getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    @DisplayName("GET /health OK döndürür")
    void healthEndpointReturnsOk() throws Exception {
        WebServer server = new WebServer(0);
        int port = server.start();
        try {
            String resp = get(port, "/health");
            assertTrue(resp.equals("OK"), resp);
        } finally {
            server.stop();
        }
    }

    @Test
    @DisplayName("POST /calistir Türkçe kaynağı çalıştırır ve çıktıyı döndürür")
    void calistirEndpointRunsCode() throws Exception {
        WebServer server = new WebServer(0);
        int port = server.start();
        try {
            String resp = post(port, "değişken x = 2\nyazdır(x + 3)\n");
            assertTrue(resp.contains("\"ok\":true"), resp);
            assertTrue(resp.contains("5"), resp);
        } finally {
            server.stop();
        }
    }

    @Test
    @DisplayName("POST /calistir hataları JSON içinde Türkçe mesajla bildirir")
    void calistirEndpointReportsErrors() throws Exception {
        WebServer server = new WebServer(0);
        int port = server.start();
        try {
            String resp = post(port, "yazdır(yok)");
            assertTrue(resp.contains("\"ok\":false"), resp);
            assertTrue(resp.contains("tanımlanmamış"), resp);
        } finally {
            server.stop();
        }
    }

    @Test
    @DisplayName("POST /calistir büyük kaynak gövdesini reddeder")
    void calistirEndpointRejectsLargeBody() throws Exception {
        WebServer server = new WebServer(0);
        int port = server.start();
        try {
            String oversizedSource = "yazdır(1)\n" + " ".repeat(70 * 1024);
            String resp = post(port, oversizedSource);
            assertTrue(resp.contains("\"ok\":false"), resp);
            assertTrue(resp.contains("Kod boyutu limiti"), resp);
        } finally {
            server.stop();
        }
    }
}
