package software.ulpgc.chess.architecture.domain.rules.piecemoves;

import software.ulpgc.chess.architecture.domain.Move;
import software.ulpgc.chess.architecture.domain.Position;
import software.ulpgc.chess.architecture.domain.rules.Rule;

public class RookMovementRule implements Rule {
    private final Position position;

    public RookMovementRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return isMovingRook(move) && isPathClear(move) && move.isStraight();
    }

    private boolean isPathClear(Move move) {
        return position.board().isPathClear(move.from(), move.to());
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    private boolean isMovingRook(Move move) {
        return position.board().pieceAt(move.from()).get().isRook();
    }
}
