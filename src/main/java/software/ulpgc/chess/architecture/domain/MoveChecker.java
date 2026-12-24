package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;

import java.util.List;
import java.util.Map;

public record MoveChecker(Position position) {
    public boolean hasAnyLegalMove() {
        Side currentSide = position.state().side();
        MoveValidator validator = new MoveValidator(position);

        List<Square> ownPieces = position.board().pieces().entrySet().stream()
                .filter(e -> e.getValue().side() == currentSide)
                .map(Map.Entry::getKey)
                .toList();

        return ownPieces.stream()
                .flatMap(from -> Square.all().stream().map(to -> new Move(from, to)))
                .anyMatch(validator::isLegal);
    }
}
