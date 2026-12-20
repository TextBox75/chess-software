package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;

public class JoinRoomUseCase {

    private final RoomStore store;

    public JoinRoomUseCase(RoomStore store) {
        this.store = store;
    }

    public Room execute(String code, Player joiner) {
        Room room = store.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("No existe la sala: " + code));

        Room updated = room.join(joiner);
        store.save(updated);
        return updated;
    }
}