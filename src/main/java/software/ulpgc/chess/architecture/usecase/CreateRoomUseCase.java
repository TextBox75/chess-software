package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;

public class CreateRoomUseCase {
    private final RoomStore store;

    public CreateRoomUseCase(RoomStore store) {
        this.store = store;
    }

    public Room execute(Player creator) {
        Room room = Room.initial(creator);
        while (isPresent(room.code())) room = Room.initial(creator);
        store.save(room);
        return room;
    }

    public boolean isPresent(String code) {
        return store.findByCode(code).isPresent();
    }
}
