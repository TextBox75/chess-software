package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.model.room.RoomStatus;

import java.util.Optional;

import static software.ulpgc.chess.architecture.model.room.RoomStatus.*;
import static software.ulpgc.chess.architecture.model.room.RoomStatus.PLAYING;

public class RoomEngine {
    private final Room room;

    public RoomEngine(Room room) {
        this.room = room;
    }

    public Room join(Player player) {
        if (room.status() != WAITING) throw new IllegalStateException("La sala no está disponible para unirse.");
        return new Room(
                room.name(),
                room.code(),
                PLAYING,
                room.whitePlayer(),
                Optional.of(player),
                room.game()
        );
    }

    public Room play(Square from, Square to, Optional<Piece> promotion) {
        if (room.status() != PLAYING) {
            throw new IllegalStateException("No se puede jugar en una sala con estado: " + room.status());
        }

        Game nextGame = new GameEngine(room.game()).play(from, to, promotion);
        RoomStatus nextStatus = nextGame.isFinished() ? FINISHED : PLAYING;

        return new Room(
                room.name(),
                room.code(),
                nextStatus,
                room.whitePlayer(),
                room.blackPlayer(),
                nextGame
        );
    }

    public Room resign(Side side) {
        if (room.status() != PLAYING) {
            throw new IllegalStateException("No se puede rendir en una sala con estado: " + room.status());
        }

        return new Room(
                room.name(),
                room.code(),
                FINISHED,
                room.whitePlayer(),
                room.blackPlayer(),
                new GameEngine(room.game()).resign(side)
        );
    }
}
