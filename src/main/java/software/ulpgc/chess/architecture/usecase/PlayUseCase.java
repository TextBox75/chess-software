package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;

public record PlayUseCase(RoomStore store, Room room, Player player, Square from, Square to) implements RoomUseCase {

    @Override
    public Room execute() {
        validateTurn(room, player);
        Room updated = room.play(from, to);
        store.save(updated);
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
