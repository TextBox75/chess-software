package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Side;

import java.util.List;
import java.util.Optional;

public record Position(Board board, State state) {
    private static final List<MoveSolver> SOLVERS = List.of(
            new CastlingSolver(),
            new EnPassantSolver(),
            new NormalMoveSolver()
    );

    private static final List<StateUpdater> UPDATERS = List.of(
            new CastlingRightUpdater(),
            new EnPassantUpdater()
    );

    public static Position initial() {
        return new Position(Board.initial(), State.initial());
    }

    public Position next(Move move) {
        return new Position(nextBoard(move), nextState(move));
    }

    private Board nextBoard(Move move) {
        return SOLVERS.stream()
                .map(e -> e.solve(this, move))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Ningún solver pudo aplicar el movimiento: " + move));
    }

    private State nextState(Move move) {
        State updated = UPDATERS.stream()
                .reduce(
                        this.state(),
                        (currentState, updater) -> updater.update(currentState, this, move),
                        (s1, s2) -> s2
                );
        return this.state().next(updated.castlingRights(), updated.enPassantTarget());
    }

    public boolean canCastleKingSide() {
        return state.castlingRights().contains(
                state.side() == Side.WHITE ? CastlingRight.WHITE_KING_SIDE : CastlingRight.BLACK_KING_SIDE);
    }

    public boolean canCastleQueenSide() {
        return state.castlingRights().contains(
                state.side() == Side.WHITE ? CastlingRight.WHITE_QUEEN_SIDE : CastlingRight.BLACK_QUEEN_SIDE);
    }
}
