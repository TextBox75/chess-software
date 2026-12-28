package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.domain.RoomEngine;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.model.room.RoomStatus;
import software.ulpgc.chess.architecture.ports.Store;

import java.util.Optional;

import static software.ulpgc.chess.architecture.model.room.RoomStatus.WAITING;

public record PlayUseCase(
        Store<Room, String> roomStore,
        Store<Player, Integer> playerStore,
        int id,
        String code,
        Square from,
        Square to)
        implements UseCase<Room> {

    @Override
    public Room execute() {
        Optional<Player> player = playerStore.fetch(id);

        if (player.isEmpty()) {
            throw new IllegalStateException("Player " + id + " not found");
        }

        Optional<Room> room = roomStore.fetch(code);

        if (room.isEmpty()) {
            throw new IllegalStateException("Room " + code + " not found");
        }

        if (room.get().status() == WAITING) {
            throw new IllegalStateException("Room " + code + " is in WAITING state");
        }

        validateTurn(room.get(), player.get());
        Room updated = new RoomEngine(room.get()).play(from, to);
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
