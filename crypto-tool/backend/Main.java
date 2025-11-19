import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);

        server.createContext("/encrypt", new EncryptHandler());
        server.createContext("/decrypt", new DecryptHandler());

        server.setExecutor(null);
        System.out.println("Server running on http://localhost:8000");
        server.start();
    }

    // ========== Handlers ==========

    static class EncryptHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendPlainText(exchange, 405, "Only POST allowed");
                return;
            }

            String body = readBody(exchange);
            Map<String, String> params = parseFormData(body);

            String text = params.getOrDefault("text", "");
            int key = 3;
            try {
                if (params.containsKey("key")) {
                    key = Integer.parseInt(params.get("key"));
                }
            } catch (NumberFormatException ignored) {}

            String encrypted = EncryptionService.encryptCaesar(text, key);
            LogService.log("ENCRYPT", text, encrypted);

            // Simple JSON-like response
            String resp = "{\"result\":\"" + escapeJson(encrypted) + "\"}";
            sendJson(exchange, 200, resp);
        }
    }

    static class DecryptHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendPlainText(exchange, 405, "Only POST allowed");
                return;
            }

            String body = readBody(exchange);
            Map<String, String> params = parseFormData(body);

            String text = params.getOrDefault("text", "");
            int key = 3;
            try {
                if (params.containsKey("key")) {
                    key = Integer.parseInt(params.get("key"));
                }
            } catch (NumberFormatException ignored) {}

            String decrypted = EncryptionService.decryptCaesar(text, key);
            LogService.log("DECRYPT", text, decrypted);

            String resp = "{\"result\":\"" + escapeJson(decrypted) + "\"}";
            sendJson(exchange, 200, resp);
        }
    }

    // ========== Helpers ==========

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Map<String, String> parseFormData(String body) throws UnsupportedEncodingException {
        Map<String, String> map = new HashMap<>();
        if (body == null || body.isEmpty()) return map;

        String[] pairs = body.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                String key = URLDecoder.decode(kv[0], "UTF-8");
                String value = URLDecoder.decode(kv[1], "UTF-8");
                map.put(key, value);
            }
        }
        return map;
    }

    private static void sendPlainText(HttpExchange exchange, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        addCorsHeaders(exchange);
        exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        addCorsHeaders(exchange);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
