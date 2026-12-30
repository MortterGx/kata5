package software.ulpgc.katas;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class CatalogService {
    private final String serviceName;
    private final String nodeId;
    private final String apiPath;
    private final String payload;
    private final HttpServer server;

    public CatalogService(String serviceName, String nodeId, String version, int port) throws IOException {
        this.serviceName = serviceName;
        this.nodeId = nodeId;
        this.apiPath = "/api/" + version + "/books";
        this.payload = buildPayload(version);
        this.server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        this.server.createContext("/health", this::handleHealth);
        this.server.createContext(this.apiPath, this::handleBooks);
        this.server.createContext("/", exchange -> sendJson(exchange, 404,
                "{\"error\":\"Ruta no encontrada\"}"));
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    public int port() {
        return server.getAddress().getPort();
    }

    public String apiPath() {
        return apiPath;
    }

    private void handleHealth(HttpExchange exchange) throws IOException {
        String json = "{\"status\":\"ok\",\"service\":\"" + escape(serviceName)
                + "\",\"node\":\"" + escape(nodeId) + "\"}";
        sendJson(exchange, 200, json);
    }

    private void handleBooks(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Método no permitido\"}");
            return;
        }
        sendJson(exchange, 200, payload);
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("X-Node", nodeId);
        exchange.sendResponseHeaders(status, bytes.length);
        try (var out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static String buildPayload(String version) {
        if ("v2".equalsIgnoreCase(version)) {
            return "[{\"id\":1,\"title\":\"The Island\",\"year\":2020,\"edition\":\"v2\"},"
                    + "{\"id\":2,\"title\":\"Dune\",\"year\":1965,\"edition\":\"v2\"}]";
        }
        return "[{\"id\":1,\"title\":\"The Island\",\"year\":2020},"
                + "{\"id\":2,\"title\":\"Dune\",\"year\":1965}]";
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
