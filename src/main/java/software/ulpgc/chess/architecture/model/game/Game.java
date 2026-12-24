package software.ulpgc.chess.architecture.model.game;

import java.util.List;

import static software.ulpgc.chess.architecture.model.game.GameStatus.*;

public record Game(Position position, GameStatus status, List<Move> moves) {
    public static Game initial() {
        return new Game(
                Position.initial(),
                PLAYING,
                List.of()
        );
    }

    public boolean isFinished() {
        return this.status == CHECKMATE || this.status == STALEMATE;
    }
}
