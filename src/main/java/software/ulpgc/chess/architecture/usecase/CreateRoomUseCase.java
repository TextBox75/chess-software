package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Store;

import java.util.Optional;

public record CreateRoomUseCase(Store<Room, String> roomStore, Store<Player, Integer> playerStore, String name, int id) implements UseCase<Room> {
    @Override
    public Room execute() {

        Optional<Player> creator = playerStore.fetch(id);

        if (creator.isEmpty()) {
            throw new IllegalArgumentException("Player " + id + " not found");
        }

        playerStore.fetch(id);

        Room room = Room.initial(name, creator.get());
        while (isPresent(room.code())) room = Room.initial(name, creator.get());
        roomStore.save(room);
        return room;
    }

    public boolean isPresent(String code) {
        return roomStore.fetch(code).isPresent();
    }
}
