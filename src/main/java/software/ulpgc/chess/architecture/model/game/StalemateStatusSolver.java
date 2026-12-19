package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.domain.AttackDetector;

import java.util.Optional;

public class StalemateStatusSolver implements GameStatusSolver {
    @Override
    public Optional<GameStatus> solve(Position position) {
        if (!new AttackDetector(position).isInCheck(position.state().side())
                && !new MoveChecker().hasAnyLegalMove(position)) {
            return Optional.of(GameStatus.STALEMATE);
        }
        return Optional.empty();
    }
}
