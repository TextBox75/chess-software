package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.domain.AttackDetector;

import java.util.Optional;

import static software.ulpgc.chess.architecture.model.game.GameStatus.CHECK;

public class CheckStatusSolver implements GameStatusSolver {
    @Override
    public Optional<GameStatus> solve(GameStatusContext context) {
        if (context.inCheck() && context.hasLegalMoves()) return Optional.of(CHECK);
        return Optional.empty();
    }
}
