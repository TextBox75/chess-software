package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.model.room.RoomStatus;
import software.ulpgc.chess.architecture.ports.Store;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRoomStore implements Store<Room, String> {
    private final Map<String, Room> rooms = new HashMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.code(), room);
    }

    @Override
    public Optional<Room> fetch(String id) {
        return Optional.ofNullable(rooms.get(id));
    }

    @Override
    public List<Room> fetchAll() {
        return rooms.values().stream().toList();
    }
}
