package software.ulpgc.chess.architecture.domain.updaters;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.model.game.State;

import java.util.Optional;

public class EnPassantUpdater implements StateUpdater {
    @Override
    public State update(State current, Position position, Move move) {
        Piece movedPiece = position.board().pieceAt(move.from()).orElseThrow();
        Optional<Square> nextTarget = Optional.empty();
        if (movedPiece.isPawn() && move.isVertical() && move.rankDifference() == 2) nextTarget = calculateTarget(move);
        return new State(current.side(), current.castlingRights(), nextTarget);
    }

    private Optional<Square> calculateTarget(Move move) {
        int middleRank = (move.from().rankIndex() + move.to().rankIndex()) / 2;
        return Optional.of(Square.at(move.from().fileIndex(), middleRank));
    }
}
