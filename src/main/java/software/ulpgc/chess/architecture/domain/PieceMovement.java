package software.ulpgc.chess.architecture.domain;

public interface PieceMovement {
    boolean isMoveValid(Square from, Square to);
}
