package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.RoomStore;

public class PlayUseCase {

    private final RoomStore store;

    public PlayUseCase(RoomStore store) {
        this.store = store;
    }

    public Room execute(String code, Player player, Square from, Square to) {
        Room room = store.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("No existe la sala: " + code));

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
