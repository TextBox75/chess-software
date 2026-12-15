package software.ulpgc.chess.architecture.domain.rules.piecemoves;

import software.ulpgc.chess.architecture.domain.Move;
import software.ulpgc.chess.architecture.domain.Position;
import software.ulpgc.chess.architecture.domain.rules.Rule;

public class QueenMovementRule implements Rule {
    private final Position position;

    public QueenMovementRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return isMovingQueen(move) && isPathClear(move) && (move.isDiagonal() || move.isStraight());
    }

    private boolean isPathClear(Move move) {
        return position.board().isPathClear(move.from(), move.to());
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    private boolean isMovingQueen(Move move) {
        return position.board().pieceAt(move.from()).get().isQueen();
    }
}

