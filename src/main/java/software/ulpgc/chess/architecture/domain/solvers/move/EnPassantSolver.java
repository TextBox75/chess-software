package software.ulpgc.chess.architecture.domain.solvers.move;

import software.ulpgc.chess.architecture.domain.rules.piecemoves.EnPassantRule;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.MoveSolver;
import software.ulpgc.chess.architecture.model.game.Position;

import java.util.Optional;

public class EnPassantSolver implements MoveSolver {
    @Override
    public Optional<Board> solve(Position position, Move move) {
        if (!new EnPassantRule(position).isLegal(move)) {
            return Optional.empty();
        }

        Square captured = Square.at(move.to().fileIndex(), move.from().rankIndex());
        Board nextBoard = position.board().without(captured);
        nextBoard = nextBoard.next(move.from(), move.to());

        return Optional.of(nextBoard);
    }
}
