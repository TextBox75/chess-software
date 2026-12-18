package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;
import java.util.Set;

public record State(Side side, Set<CastlingRight> castlingRights, Optional<Square> enPassantTarget) {

    public static State initial() {
        return new State(Side.WHITE, CastlingRight.all(), Optional.empty());
    }

    public State next(Set<CastlingRight> revokedRights, Optional<Square> square) {
        this.castlingRights.removeAll(revokedRights);
        return new State(side.opposite(), Set.copyOf(this.castlingRights), square);
    }
}
