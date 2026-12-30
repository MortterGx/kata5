package software.ulpgc.katas;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class ChatService {
    public record Message(String room, String user, String text) {}
    private final RoomRepository rooms;
    private final Map<String, Map<Consumer<Message>, Participant>> listeners = new ConcurrentHashMap<>();
    public ChatService(RoomRepository rooms) { this.rooms = rooms; }
    public Room create(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Nombre de sala vacío");
        Room room = new Room(UUID.randomUUID().toString(), name.strip());
        rooms.save(room);
        return room;
    }
    public List<Room> list() { return rooms.all(); }
    public void join(String room, String user, Consumer<Message> listener) {
        if (user == null || user.isBlank()) throw new IllegalArgumentException("Usuario no identificado");
        if (rooms.find(room).isEmpty()) throw new NoSuchElementException("Sala inexistente");
        listeners.computeIfAbsent(room, key -> new ConcurrentHashMap<>()).put(listener, new Participant(user));
    }
    public List<Participant> participants(String room) {
        return List.copyOf(listeners.getOrDefault(room, Map.of()).values());
    }
    public void leave(String room, Consumer<Message> listener) {
        var group = listeners.get(room);
        if (group != null) {
            group.remove(listener);
            if (group.isEmpty()) listeners.remove(room, group);
        }
    }
    public void send(String room, String user, String text) {
        if (user == null || user.isBlank()) throw new IllegalArgumentException("Usuario no identificado");
        if (text == null || text.isBlank()) throw new IllegalArgumentException("Mensaje vacío");
        if (rooms.find(room).isEmpty()) throw new NoSuchElementException("Sala inexistente");
        var message = new Message(room, user, text);
        for (var listener : listeners.getOrDefault(room, Map.of()).keySet()) listener.accept(message);
    }
}
