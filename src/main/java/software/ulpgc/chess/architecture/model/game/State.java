package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.board.Side;

import java.util.Set;

public record State(Side side, Set<CastlingRight> castlingRights) {

    public static State initial() {
        return new State(Side.WHITE, CastlingRight.all());
    }

    public State next(Set<CastlingRight> revokedRights) {
        this.castlingRights.removeAll(revokedRights);
        return new State(side.opposite(), Set.copyOf(this.castlingRights));
    }
}
