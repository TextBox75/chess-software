package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.solvers.move.*;
import software.ulpgc.chess.architecture.domain.updaters.CastlingRightUpdater;
import software.ulpgc.chess.architecture.domain.updaters.EnPassantUpdater;
import software.ulpgc.chess.architecture.domain.updaters.StateUpdater;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.model.game.State;

import java.util.List;
import java.util.function.Predicate;

public class PositionUpdater {
    private final Position position;
    private final List<StateUpdater> updaters;
    private final List<SolverEntry> solvers;

    private record SolverEntry(Predicate<Move> condition, MoveSolver solver) {}

    public PositionUpdater(Position position) {
        this.position = position;
        this.solvers = createSolversFor();
        this.updaters = createUpdatersFor();
    }

    private List<SolverEntry> createSolversFor() {
        return List.of(
                new SolverEntry(this::isCastling, new CastlingSolver()),
                new SolverEntry(this::isEnPassant, new EnPassantSolver()),
                new SolverEntry(this::isPromotion, new PromotionSolver()),
                new SolverEntry(move -> true, new NormalMoveSolver())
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
                .filter(entry -> entry.condition.test(move))
                .findFirst()
                .flatMap(entry -> entry.solver().solve(position, move))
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

    private boolean isCastling(Move move) {
        return position.board().pieceAt(move.from())
                .filter(Piece::isKing)
                .isPresent()
                && move.isHorizontal()
                && move.fileDifference() == 2;
    }

    private boolean isEnPassant(Move move) {
        return position.board().pieceAt(move.from())
                .filter(Piece::isPawn)
                .isPresent()
                && position.state().enPassantTarget()
                .filter(target -> target.equals(move.to()))
                .isPresent();
    }

    private boolean isPromotion(Move move) {
        return move.promotion().isPresent();
    }
}