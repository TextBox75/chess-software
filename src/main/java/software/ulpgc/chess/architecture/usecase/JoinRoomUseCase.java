package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.PlayerStore;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.Optional;

public record JoinRoomUseCase(RoomStore rStore, PlayerStore pStore, String code, String id) implements RoomUseCase{

    @Override
    public Room execute() {

        Optional<Player> joiner = pStore.fetch(Integer.parseInt(id));

        if (joiner.isEmpty()) {
            throw new IllegalArgumentException("Player " + id + " not found");
        }

        Room room = rStore.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("No existe la sala: " + code));

        Room updated = room.join(joiner.get());
        rStore.save(updated);
        return updated;
    }
}