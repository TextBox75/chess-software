package software.ulpgc.chess.architecture.domain;

public interface PieceAttack {
    boolean isAttackValid(Square from, Square to);
}
