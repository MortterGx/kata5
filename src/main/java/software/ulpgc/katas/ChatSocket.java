package software.ulpgc.katas;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import java.util.concurrent.*;
import java.util.function.Consumer;

public class ChatSocket implements AutoCloseable {
    private final ChatService service;
    private final ServerSocket server;
    private final ExecutorService workers = Executors.newCachedThreadPool();
    public ChatSocket(ChatService service, int port) throws IOException {
        this.service = service;
        server = new ServerSocket();
        server.bind(new InetSocketAddress("127.0.0.1", port));
    }
    public int port() { return server.getLocalPort(); }
    public void start() {
        workers.submit(() -> {
            while (!server.isClosed()) {
                try {
                    Socket socket = server.accept();
                    workers.submit(() -> handle(socket));
                } catch (IOException e) {
                    if (!server.isClosed()) System.err.println("Error de conexión: " + e.getMessage());
                }
            }
        });
    }
    private void handle(Socket socket) {
        String room = null;
        Consumer<ChatService.Message> listener = null;
        try (socket;
             var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             var out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            String first = in.readLine();
            String[] parts = first == null ? new String[0] : first.split(" ", 3);
            if (parts.length != 3 || !parts[0].equals("JOIN")) {
                out.println("ERROR Usuario no identificado"); return;
            }
            room = parts[1];
            String user = parts[2];
            listener = message -> out.println("MESSAGE " + message.user() + ": " + message.text());
            try {
                service.join(room, user, listener);
                out.println("OK Conectado");
                String line;
                while ((line = in.readLine()) != null) {
                    try {
                        if (!line.startsWith("MSG ")) throw new IllegalArgumentException("Formato esperado: MSG texto");
                        service.send(room, user, line.substring(4));
                    } catch (IllegalArgumentException | NoSuchElementException e) {
                        out.println("ERROR " + e.getMessage());
                    }
                }
            } catch (IllegalArgumentException | NoSuchElementException e) {
                out.println("ERROR " + e.getMessage());
            }
        } catch (IOException e) {
            System.err.println("Cliente desconectado: " + e.getMessage());
        } finally {
            if (room != null && listener != null) service.leave(room, listener);
        }
    }
    public void close() throws IOException {
        server.close();
        workers.shutdownNow();
    }
}
