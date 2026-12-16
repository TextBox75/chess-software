package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Square;

public interface PieceAttack {
    boolean isAttackValid(Square from, Square to);
}
