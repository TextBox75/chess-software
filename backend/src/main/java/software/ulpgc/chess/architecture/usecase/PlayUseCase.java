package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.domain.RoomEngine;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Store;

import java.util.Optional;

import static software.ulpgc.chess.architecture.model.room.RoomStatus.WAITING;

public record PlayUseCase(Store<Room, String> roomStore, Store<Player, String> playerStore) implements UseCase<Room, PlayUseCase.PlayInput> {

    public record PlayInput(String playerId, String code, Square from, Square to, Optional<Piece> promotion) {
        public PlayInput(String playerId, String code, Square from, Square to) {
            this(playerId, code, from, to, Optional.empty());
        }
    }

    @Override
    public Room execute(PlayInput input) {
        Optional<Player> player = playerStore.fetch(input.playerId);

        if (player.isEmpty()) {
            throw new IllegalStateException("Player " + input.playerId + " not found");
        }

        Optional<Room> room = roomStore.fetch(input.code);

        if (room.isEmpty()) {
            throw new IllegalStateException("Room " + input.code + " not found");
        }

        if (room.get().status() == WAITING) {
            throw new IllegalStateException("Room " + input.code + " is in WAITING state");
        }

        validateTurn(room.get(), player.get());
        Room updated = new RoomEngine(room.get()).play(input.from, input.to, input.promotion);
        roomStore.save(updated);
        return updated;
    }

    private void validateTurn(Room room, Player player) {
        Side turn = room.game().position().state().side();
        Player expected = (turn == Side.WHITE) ? room.whitePlayer() : room.blackPlayer().get();
        if (!player.equals(expected)) {
            throw new IllegalStateException("No es tu turno.");
        }
    }
}
