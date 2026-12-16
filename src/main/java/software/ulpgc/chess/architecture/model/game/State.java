package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

import static java.util.stream.Collectors.toUnmodifiableSet;

public record State(Side side, Set<CastlingRight> castlingRights, Optional<Square> enPassantTarget) {

    public State {
        castlingRights = Set.copyOf(castlingRights); // copia inmutable
    }

    public static State initial() {
        return new State(Side.WHITE, EnumSet.allOf(CastlingRight.class), Optional.empty());
    }

    public boolean canCastle(Side side, boolean isKingSide) {
        return castlingRights.contains(CastlingRight.of(side, isKingSide));
    }

    public State next(Move move) {
        return new State(
                side.opposite(),
                nextCastlingRights(move),
                nextEnPassantTarget(move)
        );
    }

    private Set<CastlingRight> nextCastlingRights(Move move) {
        return castlingRights.stream()
                .filter(right -> !right.isLostBy(move))
                .collect(toUnmodifiableSet());
    }

    private Optional<Square> nextEnPassantTarget(Move move) {
        if (!move.piece().isPawn()) return Optional.empty();

        SquareDistance distance = new SquareDistance(move.from(), move.to());
        if (distance.absY() != 2) return Optional.empty();

        int middleRank = (move.from().rank().ordinal() + move.to().rank().ordinal()) / 2;
        return Optional.of(Square.of(move.from().file().ordinal(), middleRank));
    }
}