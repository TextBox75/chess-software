package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.model.room.RoomStatus;

import java.util.List;
import java.util.Optional;

public interface RoomStore {
    void save(Room room);
    Optional<Room> findByCode(String code);
    List<Room> findByStatus(RoomStatus status);
    List<Room> findAll();
}
