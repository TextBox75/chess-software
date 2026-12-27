package software.ulpgc.chess.architecture.domain.solvers.status;

import software.ulpgc.chess.architecture.model.game.GameStatus;
import software.ulpgc.chess.architecture.model.game.GameStatusContext;
import software.ulpgc.chess.architecture.model.game.GameStatusSolver;

import java.util.Optional;

import static software.ulpgc.chess.architecture.model.game.GameStatus.CHECKMATE;

public class CheckmateStatusSolver implements GameStatusSolver {
    @Override
    public Optional<GameStatus> solve(GameStatusContext context) {
        if (context.inCheck() && !context.hasLegalMoves()) return Optional.of(CHECKMATE);
        return Optional.empty();
    }
}
