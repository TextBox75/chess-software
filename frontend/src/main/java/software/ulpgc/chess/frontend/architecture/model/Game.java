package software.ulpgc.chess.frontend.architecture.model;

import java.util.List;
import java.util.Optional;

public record Game(Position position, GameStatus status, List<Move> moves, Optional<Side> winner) {
    public boolean isKingAttacked() {
        return status == GameStatus.CHECK || status == GameStatus.CHECKMATE;
    }

    public Optional<Move> lastMove() {
        return moves.isEmpty() ? Optional.empty() : Optional.of(moves.getLast());
    }
}
