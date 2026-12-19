package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.domain.AttackDetector;

import java.util.Optional;

import static software.ulpgc.chess.architecture.model.game.GameStatus.CHECKMATE;

public class CheckmateStatusSolver implements GameStatusSolver {
    @Override
    public Optional<GameStatus> solve(Position position) {
        if (new AttackDetector(position).isInCheck(position.state().side()) &&
                !new MoveChecker().hasAnyLegalMove(position)) return Optional.of(CHECKMATE);
        return Optional.empty();
    }
}
