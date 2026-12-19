package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.domain.AttackDetector;

import java.util.Optional;

public class StalemateStatusSolver implements GameStatusSolver {
    @Override
    public Optional<GameStatus> solve(GameStatusContext context) {
        if (!context.inCheck() && !context.hasLegalMoves()) return Optional.of(GameStatus.STALEMATE);
        return Optional.empty();
    }
}
