package software.ulpgc.chess.architecture.model.room;

import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Game;

import java.util.Map;

public record Room(RoomCode code, Map<Side, PlayerId> players, Game game) {
    Room join(PlayerId player) {
        return null;
    }

    Room play(PlayerId player, Square from, Square to) {
        return null;
    }
}