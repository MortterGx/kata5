package software.ulpgc.katas;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryRooms implements RoomRepository {
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    public void save(Room room) { rooms.put(room.id(), room); }
    public Optional<Room> find(String id) { return Optional.ofNullable(rooms.get(id)); }
    public List<Room> all() { return rooms.values().stream().sorted(Comparator.comparing(Room::id)).toList(); }
}
