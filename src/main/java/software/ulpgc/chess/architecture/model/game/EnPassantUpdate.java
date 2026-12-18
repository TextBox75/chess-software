package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;

public class EnPassantUpdate {
    public static Optional<Square> fetchTargetSquare(Move move, Optional<Piece> movedPiece) {
        if (!move.isVertical() || move.rankDifference() != 2 || !movedPiece.get().isPawn()) return Optional.empty();
        int middleRank = (move.from().rankIndex() + move.to().rankIndex()) / 2;
        return Optional.of(Square.at(move.from().fileIndex(), middleRank));
    }
}
