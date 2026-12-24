package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.PieceMovementRule;
import software.ulpgc.chess.architecture.domain.rules.Rule;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;

public class AttackDetector {
    private final Position position;

    public AttackDetector(Position position) {
        this.position = position;
    }

    public boolean isInCheck(Side side) {
        Piece king = side == Side.WHITE ? Piece.WhiteKing : Piece.BlackKing;
        return position.board().find(king)
                .map(s -> isSquareAttacked(position, s))
                .orElse(false);
    }

    public boolean isSquareAttacked(Position position, Square square) {
        Rule pieceRules = new PieceMovementRule(position);
        return position.board().pieces().entrySet().stream()
                .filter(e -> e.getValue().side() != position.state().side())
                .anyMatch(e -> pieceRules.isLegal(new Move(e.getKey(), square)));
    }

}
