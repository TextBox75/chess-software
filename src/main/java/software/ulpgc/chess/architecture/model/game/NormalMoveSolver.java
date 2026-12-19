package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.board.Board;

import java.util.Optional;

public record NormalMoveSolver() implements MoveSolver {
    @Override
    public Optional<Board> solve(Position position, Move move) {
        return Optional.of(position.board().next(move.from(), move.to()));
    }
}
