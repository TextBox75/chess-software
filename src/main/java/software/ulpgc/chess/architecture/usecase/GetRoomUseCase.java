package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.model.room.RoomStatus;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.List;

public class GetRoomUseCase {

    private final RoomStore store;

    public GetRoomUseCase(RoomStore store) {
        this.store = store;
    }

    public Room byCode(String code) {
        return store.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("No existe la sala: " + code));
    }

    public List<Room> available() {
        return store.findByStatus(RoomStatus.WAITING);
    }
}