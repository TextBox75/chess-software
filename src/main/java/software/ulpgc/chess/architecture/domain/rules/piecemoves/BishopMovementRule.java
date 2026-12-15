package software.ulpgc.chess.architecture.domain.rules.piecemoves;

import software.ulpgc.chess.architecture.domain.Move;
import software.ulpgc.chess.architecture.domain.Position;
import software.ulpgc.chess.architecture.domain.rules.Rule;

public class BishopMovementRule implements Rule {
    private final Position position;

    public BishopMovementRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return isMovingBishop(move) && isPathClear(move) && move.isDiagonal();
    }

    private boolean isPathClear(Move move) {
        return position.board().isPathClear(move.from(), move.to());
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    private boolean isMovingBishop(Move move) {
        return position.board().pieceAt(move.from()).get().isBishop();
    }
}
