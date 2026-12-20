package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;

public record JoinRoomRoomUseCase(RoomStore store, String code, Player joiner) implements RoomUseCase{

    @Override
    public Room execute() {
        Room room = store.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("No existe la sala: " + code));

        Room updated = room.join(joiner);
        store.save(updated);
        return updated;
    }
}