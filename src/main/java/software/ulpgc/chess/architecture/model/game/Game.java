package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.domain.AttackDetector;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static software.ulpgc.chess.architecture.model.game.GameStatus.*;

public record Game(
        Position position,
        GameStatus status,
        List<Move> moveHistory,
        MoveValidator validator
) {

    private static final List<GameStatusSolver> SOLVERS = List.of(
            new CheckStatusSolver(),
            new CheckmateStatusSolver(),
            new StalemateStatusSolver()
    );

    public static Game initial() {
        return new Game(
                Position.initial(),
                GameStatus.PLAYING,
                new ArrayList<>(),
                new MoveValidator(Position.initial())
        );
    }

    public Game play(Square from, Square to) {
        Move move = new Move(from, to);

        if (this.validator.isLegal(move)) return this;

        Position nextPosition = this.position.next(move);

        return new Game(
                nextPosition,
                checkGameStatus(nextPosition),
                Stream.concat(this.moveHistory.stream(), Stream.of(move)).toList(),
                new MoveValidator(nextPosition)
        );
    }

    private GameStatus checkGameStatus(Position position) {

        GameStatusContext context = new GameStatusContext(
                new AttackDetector(this.position).isInCheck(this.position.state().side()),
                new MoveChecker(position).hasAnyLegalMove()
        );

        return SOLVERS.stream()
                .map(resolver -> resolver.solve(context))
                .flatMap(Optional::stream)
                .findFirst()
                .orElse(PLAYING);
    }

    public boolean isFinished() {
        return this.status == CHECKMATE || this.status == STALEMATE;
    }
}
