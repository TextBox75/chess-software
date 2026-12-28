package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.solvers.status.GameStatusSolver;
import software.ulpgc.chess.architecture.domain.solvers.status.CheckStatusSolver;
import software.ulpgc.chess.architecture.domain.solvers.status.CheckmateStatusSolver;
import software.ulpgc.chess.architecture.domain.solvers.status.StalemateStatusSolver;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class GameEngine {
    private final Game game;

    private final List<GameStatusSolver> solvers;

    public GameEngine(Game game) {
        this.game = game;
        this.solvers = createSolversFor();
    }

    private List<GameStatusSolver> createSolversFor() {
        return List.of(
                new CheckStatusSolver(),
                new CheckmateStatusSolver(),
                new StalemateStatusSolver()
        );
    }

    public Game play(Square from, Square to) {
        Move move = new Move(from, to);
        if (!new MoveValidator(game.position()).isLegal(move)) return game;

        Position nextPosition = new PositionUpdater(this.game.position()).next(move);
        GameStatus nextStatus = statusFor(nextPosition);

        return new Game(
                nextPosition,
                nextStatus,
                Stream.concat(game.moves().stream(), Stream.of(move)).toList()
        );
    }

    private GameStatus statusFor(Position position) {
        GameStatusContext context = new GameStatusContext(
                new AttackDetector(position).isInCheck(position.state().side()),
                new MoveChecker(position).hasAnyLegalMove()
        );

        return solvers.stream()
                .map(solver -> solver.solve(context))
                .flatMap(Optional::stream)
                .findFirst()
                .orElse(GameStatus.PLAYING);
    }
}