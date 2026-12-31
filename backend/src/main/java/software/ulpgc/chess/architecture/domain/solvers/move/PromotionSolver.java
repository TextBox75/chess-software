package software.ulpgc.chess.architecture.domain.solvers.move;

import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;

import java.util.Optional;

public class PromotionSolver implements MoveSolver {
    @Override
    public Optional<Board> solve(Position position, Move move) {
        Board board = position.board().without(move.from());
        board = board.with(move.to(), move.promotion().get());
        return Optional.of(board);
    }
}
