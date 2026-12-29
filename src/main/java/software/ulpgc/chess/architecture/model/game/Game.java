package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.board.Side;

import java.util.List;
import java.util.Optional;

import static software.ulpgc.chess.architecture.model.game.GameStatus.*;

public record Game(Position position, GameStatus status, List<Move> moves, Optional<Side> winner) {
    public static Game initial() {
        return new Game(
                Position.initial(),
                ACTIVE,
                List.of(),
                Optional.empty()
        );
    }

    public boolean isFinished() {
        return this.status == CHECKMATE ||
                this.status == STALEMATE ||
                this.status == RESIGNED;
    }
}