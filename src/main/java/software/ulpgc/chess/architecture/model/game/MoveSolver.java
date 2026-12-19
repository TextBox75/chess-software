package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.board.Board;

import java.util.Optional;

public interface MoveSolver {
    Optional<Board> solve(Position position, Move move);
}
