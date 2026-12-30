package software.ulpgc.katas;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import java.net.*;
import java.net.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

class ChatServiceTest {
    @Test void httpAndSocketBroadcast() throws Exception {
        var service = new ChatService(new MemoryRooms());
        var http = new ChatHttp(service).start(0);
        try (var tcp = new ChatSocket(service, 0)) {
            tcp.start();
            var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + http.getAddress().getPort() + "/rooms"))
                    .POST(HttpRequest.BodyPublishers.ofString("{\"name\":\"Sala\"}")).build();
            var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            assertEquals(201, response.statusCode());
            String id = service.list().get(0).id();
            try (var a = new Socket("127.0.0.1", tcp.port()); var b = new Socket("127.0.0.1", tcp.port())) {
                a.setSoTimeout(5000); b.setSoTimeout(5000);
                var ar = new BufferedReader(new InputStreamReader(a.getInputStream(), StandardCharsets.UTF_8));
                var br = new BufferedReader(new InputStreamReader(b.getInputStream(), StandardCharsets.UTF_8));
                var aw = new PrintWriter(a.getOutputStream(), true);
                var bw = new PrintWriter(b.getOutputStream(), true);
                aw.println("JOIN " + id + " Ana"); assertEquals("OK Conectado", ar.readLine());
                bw.println("JOIN " + id + " Luis"); assertEquals("OK Conectado", br.readLine());
                aw.println("MSG hola");
                assertEquals("MESSAGE Ana: hola", br.readLine());
                assertEquals("MESSAGE Ana: hola", ar.readLine());
                aw.println("MSG "); assertEquals("ERROR Mensaje vacío", ar.readLine());
            }
        } finally { http.stop(0); }
    }
    @Test void tracksConnectedParticipants() {
        var service = new ChatService(new MemoryRooms());
        var room = service.create("Sala");
        java.util.function.Consumer<ChatService.Message> listener = message -> {};
        service.join(room.id(), "Ana", listener);
        assertEquals(List.of(new Participant("Ana")), service.participants(room.id()));
        service.leave(room.id(), listener);
        assertTrue(service.participants(room.id()).isEmpty());
    }
    @Test void rejectsUnknownRoomAndEmptyMessage() {
        var service = new ChatService(new MemoryRooms());
        assertThrows(NoSuchElementException.class, () -> service.join("missing", "Ana", m -> {}));
        assertThrows(IllegalArgumentException.class, () -> service.send("missing", "Ana", ""));
    }
}
