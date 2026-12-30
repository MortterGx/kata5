package software.ulpgc.katas;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    void save(Room room);
    Optional<Room> find(String id);
    List<Room> all();
}
