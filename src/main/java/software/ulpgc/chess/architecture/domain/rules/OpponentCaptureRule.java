package software.ulpgc.chess.architecture.domain.rules;

import org.jetbrains.annotations.NotNull;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.model.board.Side;

import java.util.Optional;

public class OpponentCaptureRule implements Rule {
    private final Position position;

    public OpponentCaptureRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        Optional<Piece> piece = pieceToCapture(move);
        return piece.isEmpty() || piece.get().side() != sideToMove();
    }

    @NotNull
    private Optional<Piece> pieceToCapture(Move move) {
        return position.board().pieceAt(move.to());
    }

    private Side sideToMove() {
        return position.state().side();
    }
}
