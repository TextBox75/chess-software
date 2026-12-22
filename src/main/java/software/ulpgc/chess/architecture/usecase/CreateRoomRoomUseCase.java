package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;

public record CreateRoomRoomUseCase(RoomStore store, String name, Player creator) implements RoomUseCase {
    @Override
    public Room execute() {
        Room room = Room.initial(name, creator);
        while (isPresent(room.code())) room = Room.initial(name, creator);
        store.save(room);
        return room;
    }

    public boolean isPresent(String code) {
        return store.findByCode(code).isPresent();
    }
}
