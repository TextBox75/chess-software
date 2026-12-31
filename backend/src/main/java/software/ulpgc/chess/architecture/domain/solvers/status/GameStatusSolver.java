package software.ulpgc.chess.architecture.domain.solvers.status;

import software.ulpgc.chess.architecture.model.game.GameStatus;
import software.ulpgc.chess.architecture.model.game.GameStatusContext;

import java.util.Optional;

public interface GameStatusSolver {
    Optional<GameStatus> solve(GameStatusContext context);
}
