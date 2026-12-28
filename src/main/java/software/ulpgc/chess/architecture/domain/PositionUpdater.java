package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.solvers.move.MoveSolver;
import software.ulpgc.chess.architecture.domain.solvers.move.CastlingSolver;
import software.ulpgc.chess.architecture.domain.solvers.move.EnPassantSolver;
import software.ulpgc.chess.architecture.domain.solvers.move.NormalMoveSolver;
import software.ulpgc.chess.architecture.domain.updaters.CastlingRightUpdater;
import software.ulpgc.chess.architecture.domain.updaters.EnPassantUpdater;
import software.ulpgc.chess.architecture.domain.updaters.StateUpdater;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.model.game.State;

import java.util.List;
import java.util.Optional;

public class PositionUpdater {

    private final Position position;
    private final List<MoveSolver> solvers;
    private final List<StateUpdater> updaters;

    public PositionUpdater(Position position) {
        this.position = position;
        this.solvers = createSolversFor();
        this.updaters = createUpdatersFor();
    }

    private List<MoveSolver> createSolversFor() {
        return List.of(
                new CastlingSolver(),
                new EnPassantSolver(),
                new NormalMoveSolver()
        );
    }

    private List<StateUpdater> createUpdatersFor() {
        return List.of(
                new CastlingRightUpdater(),
                new EnPassantUpdater()
        );
    }

    public Position next(Move move) {
        return new Position(nextBoard(move), nextState(move));
    }

    private Board nextBoard(Move move) {
        return solvers.stream()
                .map(e -> e.solve(this.position, move))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Ningún solver pudo aplicar el movimiento: " + move));
    }

    private State nextState(Move move) {
        State updated = updaters.stream()
                .reduce(
                        this.position.state(),
                        (currentState, updater) -> updater.update(currentState, this.position, move),
                        (s1, s2) -> s2
                );
        return this.position.state().next(updated.castlingRights(), updated.enPassantTarget());
    }
}