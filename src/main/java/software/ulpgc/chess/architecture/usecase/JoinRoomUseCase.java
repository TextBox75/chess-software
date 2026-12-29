package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.domain.RoomEngine;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Store;

import java.util.Optional;

public record JoinRoomUseCase(Store<Room, String> roomStore, Store<Player, String> playerStore) implements UseCase<Room, JoinRoomUseCase.JoinRoomInput> {

    public record JoinRoomInput(String code, String playerId) {}

    @Override
    public Room execute(JoinRoomInput input) {
        Optional<Player> joiner = playerStore.fetch(input.playerId());

        if (joiner.isEmpty()) {
            throw new IllegalArgumentException("Player " + input.playerId + " not found");
        }

        Room room = roomStore.fetch(input.code).orElseThrow(() -> new IllegalArgumentException("No existe la sala: " + input.code));

        if (room.whitePlayer().id().equals(joiner.get().id())) {
            throw new IllegalStateException("El jugador ya está en esta sala");
        }

        Room updated = new RoomEngine(room).join(joiner.get());
        roomStore.save(updated);
        return updated;
    }
}