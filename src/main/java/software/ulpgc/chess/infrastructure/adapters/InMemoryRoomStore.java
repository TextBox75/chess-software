package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.model.room.RoomStatus;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRoomStore implements RoomStore {
    private final Map<String, Room> rooms = new HashMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.code(), room);
    }

    @Override
    public Optional<Room> findByCode(String code) {
        return Optional.ofNullable(rooms.get(code));
    }

    @Override
    public List<Room> findByStatus(RoomStatus status) {
        return rooms.values().stream()
                .filter(room -> room.status() == status)
                .toList();
    }

    @Override
    public List<Room> findAll() {
        return rooms.values().stream().toList();
    }
}
