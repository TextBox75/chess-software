package software.ulpgc.chess.architecture.domain;

import org.eclipse.jetty.io.ConnectionStatistics;
import software.ulpgc.chess.architecture.domain.solvers.status.GameStatusSolver;
import software.ulpgc.chess.architecture.domain.solvers.status.CheckStatusSolver;
import software.ulpgc.chess.architecture.domain.solvers.status.CheckmateStatusSolver;
import software.ulpgc.chess.architecture.domain.solvers.status.StalemateStatusSolver;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static software.ulpgc.chess.architecture.model.game.GameStatus.*;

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
        return play(from, to, Optional.empty());
    }

    public Game play(Square from, Square to, Optional<Piece> promotion) {
        return play(new Move(from, to, promotion));
    }

    public Game play(Move move) {
        if (!new MoveValidator(game.position()).isLegal(move)) {
            throw new IllegalStateException("El movimiento no es valido");
        }

        if (this.game.status() != ACTIVE && this.game.status() != CHECK) {
            throw new IllegalStateException("El juego ha acabado");
        }

        Position nextPosition = new PositionUpdater(this.game.position()).next(move);
        GameStatus nextStatus = statusFor(nextPosition);

        return new Game(
                nextPosition,
                nextStatus,
                Stream.concat(game.moves().stream(), Stream.of(move)).toList(),
                fetchWinner(nextPosition, nextStatus)
        );
    }

    public Game resign(Side side) {
        if (game.status() != GameStatus.ACTIVE) {
            throw new IllegalStateException("El juego ha acabado");
        }
        return new Game(game.position(), RESIGNED, game.moves(), Optional.of(side.opposite()));
    }

    private Optional<Side> fetchWinner(Position nextPosition, GameStatus nextStatus) {
        return switch (nextStatus) {
            case CHECKMATE -> Optional.of(nextPosition.state().side().opposite());
            default -> Optional.empty();
        };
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
                .orElse(GameStatus.ACTIVE);
    }
}