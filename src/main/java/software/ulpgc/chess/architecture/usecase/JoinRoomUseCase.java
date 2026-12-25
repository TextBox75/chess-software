package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.domain.RoomEngine;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Store;

import java.util.Optional;

public record JoinRoomUseCase(Store<Room, String> roomStore, Store<Player, Integer> playerStore, String code, int id) implements UseCase<Room> {

    @Override
    public Room execute() {
        Optional<Player> joiner = playerStore.fetch(id);

        if (joiner.isEmpty()) {
            throw new IllegalArgumentException("Player " + id + " not found");
        }

        Room room = roomStore.fetch(code).orElseThrow(() -> new IllegalArgumentException("No existe la sala: " + code));

        Room updated = new RoomEngine(room).join(joiner.get());
        roomStore.save(updated);
        return updated;
    }
}