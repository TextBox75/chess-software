package software.ulpgc.chess.architecture.domain.rules.piecemoves;

import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;

import static software.ulpgc.chess.architecture.model.board.Rank.R4;
import static software.ulpgc.chess.architecture.model.board.Rank.R5;

public class EnPassantRule implements Rule {
    private final Position position;

    public EnPassantRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return isPawnMove(move)
                && isInCorrectRow(move)
                && isTargetSquare(move)
                && isDiagonalStep(move)
                && isEnemyPawnBeside(move);
    }

    private boolean isPawnMove(Move move) {
       return this.position.board().pieceAt(move.from()).filter(Piece::isPawn).isPresent();
    }

    private boolean isInCorrectRow(Move move) {
        Piece pawn = this.position.board().pieceAt(move.from()).get();
        return pawn.side() == Side.WHITE ? move.from().rank() == R5 : move.from().rank() == R4;
    }

    private boolean isTargetSquare(Move move) {
        return this.position.state().enPassantTarget()
                .filter(target -> target.equals(move.to()))
                .isPresent()
                && this.position.board().pieceAt(move.to()).isEmpty();
    }

    private boolean isDiagonalStep(Move move) {
        return move.isSingleStep() && move.isDiagonal();
    }

    private boolean isEnemyPawnBeside(Move move) {
        Square captured = Square.at(move.to().fileIndex(), move.from().rankIndex());
        Side side = this.position.state().side();
        return this.position.board().pieceAt(captured)
                .filter(p -> p.isPawn() && !p.isOfSide(side))
                .isPresent();
    }
}