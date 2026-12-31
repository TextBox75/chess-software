package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;

import java.util.function.Predicate;

public class MoveClassifier {

    private final Position position;

    public MoveClassifier(Position position) {
        this.position = position;
    }

    public boolean isCastling(Move move) {
        return moves(move, Piece::isKing)
                && move.isHorizontal()
                && Math.abs(move.fileDifference()) == 2;
    }

    public boolean isEnPassant(Move move) {
        return moves(move, Piece::isPawn)
                && position.state().enPassantTarget()
                .filter(move.to()::equals)
                .isPresent();
    }

    public boolean isPromotion(Move move) {
        return move.promotion().isPresent();
    }

    private boolean moves(Move move, Predicate<Piece> type) {
        return position.board().pieceAt(move.from())
                .filter(type)
                .isPresent();
    }
}
