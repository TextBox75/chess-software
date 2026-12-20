package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;

public record GetRoomRoomUseCase(String code, RoomStore store) implements RoomUseCase {
    @Override
    public Room execute() {
        return store.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("No existe la sala: " + code));
    }
}