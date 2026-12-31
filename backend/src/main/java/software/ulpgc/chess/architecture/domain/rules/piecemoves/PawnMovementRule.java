package software.ulpgc.chess.architecture.domain.rules.piecemoves;

import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.model.board.Side;

public class PawnMovementRule implements Rule {
    private final Position position;

    public PawnMovementRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return isMovingPawn(move) && (isSingleAdvance(move) || isDoubleAdvance(move) || isCapture(move));
    }

    private boolean isSingleAdvance(Move move) {
        return move.isVertical() &&
                move.rankDifference() == 1 &&
                directionOf(move) == directionOf(side()) &&
                isDestinationEmpty(move);
    }

    private boolean isDoubleAdvance(Move move) {
        return move.isVertical() &&
                isAtStartingRank(move) &&
                move.rankDifference() == 2 &&
                directionOf(move) == directionOf(side()) &&
                isPathClear(move) &&
                isDestinationEmpty(move);
    }

    private boolean isCapture(Move move) {
        return move.isDiagonal() &&
                move.rankDifference() == 1 &&
                directionOf(move) == directionOf(side()) &&
                hasEnemyPieceAtDestination(move);
    }

    private int directionOf(Side side) {
        return side == Side.WHITE ? 1 : -1;
    }

    private Side side() {
        return position.state().side();
    }

    private static int sign(int i) {
        return i > 0 ? +1 : -1;
    }

    private int directionOf(Move move) {
        return sign(move.to().rankIndex() - move.from().rankIndex());
    }

    private boolean isAtStartingRank(Move move) {
        int startingRank = pawnAtOrigin(move).isWhite() ? 1 : 6;
        return move.from().rankIndex() == startingRank;
    }

    private boolean isDestinationEmpty(Move move) {
        return position.board().pieceAt(move.to()).isEmpty();
    }

    private boolean hasEnemyPieceAtDestination(Move move) {
        return position.board().pieceAt(move.to())
                .map(target -> target.isWhite() != pawnAtOrigin(move).isWhite())
                .orElse(false);
    }

    private boolean isPathClear(Move move) {
        return position.board().isPathClear(move.from(), move.to());
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    private boolean isMovingPawn(Move move) {
        return position.board().pieceAt(move.from()).get().isPawn();
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    private Piece pawnAtOrigin(Move move) {
        return position.board().pieceAt(move.from()).get();
    }
}

