package software.ulpgc.chess.architecture.domain.solvers.move;

import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.MoveSolver;
import software.ulpgc.chess.architecture.model.game.Position;

import java.util.Optional;

public record NormalMoveSolver() implements MoveSolver {
    @Override
    public Optional<Board> solve(Position position, Move move) {
        return Optional.of(position.board().next(move.from(), move.to()));
    }
}
