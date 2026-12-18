package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.PieceMovementRule;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;

public class AttackDetector {
    private final Position position;
    private final Rule pieceRules;

    public AttackDetector(Position position) {
        this.position = position;
        this.pieceRules = createRulesFor(position);
    }

    private Rule createRulesFor(Position position) {
        return new PieceMovementRule(position);
    }

    public boolean isInCheck() {
        Piece king = this.position.state().side() == Side.WHITE ? Piece.WhiteKing : Piece.BlackKing;
        return this.position.board().find(king)
                .map(this::isSquareAttacked)
                .orElse(false);
    }

    public boolean isSquareAttacked(Square square) {
        return this.position.board().pieces().entrySet().stream()
                .filter(e -> e.getValue().side() == this.position.state().side())
                .anyMatch(e -> pieceRules.isLegal(new Move(e.getKey(), square)));
    }
}
