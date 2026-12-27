package software.ulpgc.chess.architecture.domain.rules.piecemoves;

import software.ulpgc.chess.architecture.domain.AttackDetector;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.model.board.Square;

public class CastlingRule implements Rule {
    private final Position position;
    private final AttackDetector attackDetector;

    public CastlingRule(Position position, AttackDetector attackDetector) {
        this.position = position;
        this.attackDetector = attackDetector;
    }

    @Override
    public boolean isLegal(Move move) {
        return isCastlingMove(move)
                && hasCastlingRights(move)
                && isPathClear(move)
                && !isKingInCheck()
                && !passesThroughAttackedSquare(move);
    }

    private boolean isCastlingMove(Move move) {
        return isMovingKing(move)
                && move.isHorizontal()
                && move.fileDifference() == 2;
    }

    private boolean hasCastlingRights(Move move) {
        return isKingSide(move)
                ? position.canCastleKingSide()
                : position.canCastleQueenSide();
    }

    private boolean isPathClear(Move move) {
        Square rookSquare = rookSquareFor(move);
        return position.board().isPathClear(move.from(), rookSquare);
    }

    private boolean isKingInCheck() {
        return this.attackDetector.isInCheck(position.state().side());
    }

    private boolean passesThroughAttackedSquare(Move move) {
        Square crossedSquare = crossedSquareFor(move);
        return this.attackDetector.isSquareAttacked(crossedSquare, position.state().side());
    }

    private boolean isKingSide(Move move) {
        return move.to().fileIndex() > move.from().fileIndex();
    }

    private Square crossedSquareFor(Move move) {
        int step = isKingSide(move) ? 1 : -1;
        return Square.at(move.from().fileIndex() + step, move.from().rankIndex());
    }

    private Square rookSquareFor(Move move) {
        int rookFile = isKingSide(move) ? 7 : 0;
        return Square.at(rookFile, move.from().rankIndex());
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    private boolean isMovingKing(Move move) {
        return position.board().pieceAt(move.from()).get().isKing();
    }
}
