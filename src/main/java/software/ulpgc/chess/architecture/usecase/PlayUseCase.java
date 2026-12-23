package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.PlayerStore;
import software.ulpgc.chess.architecture.ports.RoomStore;

import java.util.Optional;

public record PlayUseCase(RoomStore rStore, PlayerStore pStore, String id, String code, Square from, Square to) implements RoomUseCase {

    @Override
    public Room execute() {
        Optional<Player> player = pStore.fetch(Integer.parseInt(id));

        if (player.isEmpty()) {
            throw new IllegalStateException("Player " + id + " not found");
        }

        Optional<Room> room = rStore.findByCode(code);

        if (room.isEmpty()) {
            throw new IllegalStateException("Room " + code + " not found");
        }

        validateTurn(room.get(), player.get());
        Room updated = room.get().play(from, to);
        rStore.save(updated);
        return updated;
    }

    private void validateTurn(Room room, Player player) {
        Side turn = room.game().position().state().side();
        Player expected = (turn == Side.WHITE) ? room.whitePlayer() : room.blackPlayer();
        if (!player.equals(expected)) {
            throw new IllegalStateException("No es tu turno.");
        }
    }
}
