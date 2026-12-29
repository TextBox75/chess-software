package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;

import java.util.Optional;

public class PromotionRule implements Rule {
    private final Position position;

    public PromotionRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        Optional<Piece> piece = position.board().pieceAt(move.from());
        if (piece.isEmpty()) return false;

        Piece movingPiece = piece.get();

        if (!canPromote(movingPiece, move.to().rank())) {
            return move.promotion().isEmpty();
        }

        if (move.promotion().isEmpty()) return false;
        Piece promotedPiece = move.promotion().get();

        return isPromotionLegal(promotedPiece) &&
                isOfSameSide(movingPiece, promotedPiece);
    }

    private boolean canPromote(Piece piece, Rank rank) {
        return isPawn(piece) && isInCorrectRow(piece, rank);
    }

    private boolean isPawn(Piece piece) {
        return piece.isPawn();
    }

    private boolean isInCorrectRow(Piece piece, Rank rank) {
        return piece.isWhite() ? rank == Rank.R8 : rank == Rank.R1;
    }

    private boolean isPromotionLegal(Piece piece) {
        return piece.isQueen() || piece.isRook() || piece.isBishop() || piece.isKnight();
    }

    private boolean isOfSameSide(Piece movingPiece, Piece promotedPiece) {
        return promotedPiece.isOfSide(movingPiece.side());
    }
}