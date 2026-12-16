package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Square;

public record Position(Board board, State state) {
    public static Position initial() {
        return new Position(Board.initial(), State.initial());
    }

    public boolean canCastleKingSide() {
        return false;
    }

    public boolean canCastleQueenside() {
        return false;
    }

    public boolean isInCheck() {
        return false;
    }

    public boolean isSquareAttacked(Square crossedSquare) {
        return false;
    }
}
