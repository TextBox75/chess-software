package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.PlayerStore;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.Optional;

public record CreateRoomUseCase(RoomStore rStore, PlayerStore pStore, String name, String id) implements RoomUseCase {
    @Override
    public Room execute() {

        Optional<Player> creator = pStore.fetch(Integer.parseInt(id));

        if (creator.isEmpty()) {
            throw new IllegalArgumentException("Player " + id + " not found");
        }

        pStore.fetch(Integer.parseInt(id));

        Room room = Room.initial(name, creator.get());
        while (isPresent(room.code())) room = Room.initial(name, creator.get());
        rStore.save(room);
        return room;
    }

    public boolean isPresent(String code) {
        return rStore.findByCode(code).isPresent();
    }
}
