package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Move;
import software.ulpgc.chess.architecture.domain.Piece;
import software.ulpgc.chess.architecture.domain.Position;
import software.ulpgc.chess.architecture.domain.Side;

import java.util.Optional;

public class MovingPieceExistsRule implements Rule {
    private final Position position;

    public MovingPieceExistsRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        Side side = position.state().side();
        Optional<Piece> piece = position.board().pieceAt(move.from());
        return piece.isPresent() && piece.get().side().equals(side);
    }
}
