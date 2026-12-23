package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public record State(Side side, Set<CastlingRight> castlingRights, Optional<Square> enPassantTarget) {

    public static State initial() {
        return new State(Side.WHITE, CastlingRight.all(), Optional.empty());
    }

    public State withoutCastlingRights(Set<CastlingRight> revokedRights) {
        Set<CastlingRight> updatedRights = this.castlingRights.stream()
                .filter(right -> !revokedRights.contains(right))
                .collect(Collectors.toUnmodifiableSet());
        return new State(this.side, updatedRights, this.enPassantTarget);
    }

    public State next(Set<CastlingRight> nextCastlingRights, Optional<Square> nextEnPassantTarget) {
        return new State(this.side.opposite(), nextCastlingRights, nextEnPassantTarget);
    }
}
