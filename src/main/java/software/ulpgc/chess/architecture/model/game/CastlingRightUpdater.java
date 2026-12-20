package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class CastlingRightUpdater implements StateUpdater {

    @Override
    public State update(State current, Position position, Move move) {
        Set<CastlingRight> revoked = revokedBy(move, position.board().pieceAt(move.from()));
        return current.next(revoked, current.enPassantTarget());
    }

    public static Set<CastlingRight> revokedBy(Move move, Optional<Piece> moved) {
        Set<CastlingRight> revoked = new HashSet<>();
        if (moved.get().isKing()) revoked.addAll(rightsOf(moved.get().side()));
        revoked.addAll(rightsTiedTo(move.from()));
        revoked.addAll(rightsTiedTo(move.to()));
        return revoked;
    }

    private static Set<CastlingRight> rightsOf(Side side) {
        return side == Side.WHITE
                ? Set.of(CastlingRight.WHITE_KING_SIDE, CastlingRight.WHITE_QUEEN_SIDE)
                : Set.of(CastlingRight.BLACK_KING_SIDE, CastlingRight.BLACK_QUEEN_SIDE);
    }

    private static Set<CastlingRight> rightsTiedTo(Square square) {
        if (square.equals(Square.at("a1"))) return Set.of(CastlingRight.WHITE_QUEEN_SIDE);
        if (square.equals(Square.at("h1"))) return Set.of(CastlingRight.WHITE_KING_SIDE);
        if (square.equals(Square.at("a8"))) return Set.of(CastlingRight.BLACK_QUEEN_SIDE);
        if (square.equals(Square.at("h8"))) return Set.of(CastlingRight.BLACK_KING_SIDE);
        return Set.of();
    }
}
