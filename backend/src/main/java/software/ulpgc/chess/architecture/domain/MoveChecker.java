package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public record MoveChecker(Position position) {
    public boolean hasAnyLegalMove() {
        Side currentSide = position.state().side();
        MoveValidator validator = new MoveValidator(position);

        List<Square> ownPieces = position.board().pieces().entrySet().stream()
                .filter(e -> e.getValue().side() == currentSide)
                .map(Map.Entry::getKey)
                .toList();

        return ownPieces.stream()
                .flatMap(from -> Square.all().stream().flatMap(to -> Stream.of(
                        new Move(from, to),
                        new Move(from, to, Optional.of(queenOf(currentSide))))))
                .anyMatch(validator::isLegal);
    }

    private Piece queenOf(Side side) {
        return side == Side.WHITE ? Piece.WhiteQueen : Piece.BlackQueen;
    }
}
