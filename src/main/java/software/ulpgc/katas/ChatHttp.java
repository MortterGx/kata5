package software.ulpgc.katas;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class ChatHttp {
    private record CreateRoom(String name) {}
    private final Gson gson = new Gson();
    private final ChatService service;
    public ChatHttp(ChatService service) { this.service = service; }
    public HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/rooms", this::handle);
        server.start();
        return server;
    }
    private void handle(HttpExchange exchange) throws IOException {
        try {
            if (!exchange.getRequestURI().getPath().equals("/rooms")) {
                reply(exchange, 404, "{\"error\":\"Ruta inexistente\"}"); return;
            }
            switch (exchange.getRequestMethod()) {
                case "GET" -> reply(exchange, 200, gson.toJson(service.list()));
                case "POST" -> {
                    var input = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
                    CreateRoom request = gson.fromJson(input, CreateRoom.class);
                    if (request == null) throw new IllegalArgumentException("Petición vacía");
                    reply(exchange, 201, gson.toJson(service.create(request.name())));
                }
                default -> reply(exchange, 405, "{\"error\":\"Método no permitido\"}");
            }
        } catch (IllegalArgumentException | JsonParseException e) {
            reply(exchange, 400, gson.toJson(java.util.Map.of("error", String.valueOf(e.getMessage()))));
        } catch (RuntimeException e) {
            reply(exchange, 500, "{\"error\":\"Error interno\"}");
        } finally { exchange.close(); }
    }
    private void reply(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }
}
