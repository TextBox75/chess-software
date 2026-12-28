package software.ulpgc.chess.architecture.domain;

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
                Optional.of(Game.initial())
        );
    }

    public Room play(Square from, Square to) {
        Game nextGame = new GameEngine(room.game().get()).play(from, to);
        RoomStatus nextStatus = nextGame.isFinished() ? FINISHED : PLAYING;

        return new Room(
                room.name(),
                room.code(),
                nextStatus,
                room.whitePlayer(),
                room.blackPlayer(),
                Optional.of(nextGame)
        );
    }
}
