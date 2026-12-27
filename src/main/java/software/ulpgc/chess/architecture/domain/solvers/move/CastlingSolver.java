package software.ulpgc.chess.architecture.domain.solvers.move;

import software.ulpgc.chess.architecture.domain.AttackDetector;
import software.ulpgc.chess.architecture.domain.rules.piecemoves.CastlingRule;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.MoveSolver;
import software.ulpgc.chess.architecture.model.game.Position;

import java.util.Optional;

public class CastlingSolver implements MoveSolver {
    @Override
    public Optional<Board> solve(Position position, Move move) {
        if (!new CastlingRule(position, new AttackDetector(position)).isLegal(move)) {
            return Optional.empty();
        }

        Move rookMove = rookMoveFor(move);
        Board nextBoard = position.board()
                .next(move.from(), move.to())
                .next(rookMove.from(), rookMove.to());
        return Optional.of(nextBoard);
    }

    private Move rookMoveFor(Move kingMove) {
        int rank = kingMove.from().rankIndex();
        boolean isKingSide = kingMove.to().fileIndex() > kingMove.from().fileIndex();

        Square rookFrom = Square.at(isKingSide ? 7 : 0, rank);
        Square rookTo = Square.at(isKingSide ? 5 : 3, rank);
        return new Move(rookFrom, rookTo);
    }
}
