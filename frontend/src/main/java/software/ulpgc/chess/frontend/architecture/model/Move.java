package software.ulpgc.chess.frontend.architecture.model;

import java.util.Optional;

public record Move(Square from, Square to, Optional<Piece> promotion) {
    public Move(Square from, Square to) {
        this(from, to, Optional.empty());
    }

    public Move promotingTo(Piece piece) {
        return new Move(from, to, Optional.of(piece));
    }
}
