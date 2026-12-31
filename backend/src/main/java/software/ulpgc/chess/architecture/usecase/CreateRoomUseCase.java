package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Store;

import java.util.Optional;

public record CreateRoomUseCase(Store<Room, String> roomStore, Store<Player, String> playerStore) implements UseCase<Room, CreateRoomUseCase.CreateRoomInput> {

    public record CreateRoomInput(String name, String playerId) {}

    @Override
    public Room execute(CreateRoomInput input) {
        if (input.name() == null || input.name().isBlank()) {
            throw new IllegalArgumentException("El nombre de la sala es obligatorio");
        }

        Optional<Player> creator = playerStore.fetch(input.playerId());

        if (creator.isEmpty()) {
            throw new IllegalArgumentException("Player " + input.playerId + " not found");
        }

        Room room = Room.initial(input.name, creator.get());
        while (isPresent(room.code())) room = Room.initial(input.name, creator.get());
        roomStore.save(room);
        return room;
    }

    public boolean isPresent(String code) {
        return roomStore.fetch(code).isPresent();
    }
}
