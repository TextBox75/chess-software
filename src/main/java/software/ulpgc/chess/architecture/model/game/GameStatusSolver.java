package software.ulpgc.chess.architecture.model.game;

import java.util.Optional;

public interface GameStatusSolver {
    Optional<GameStatus> solve(GameStatusContext context);
}
