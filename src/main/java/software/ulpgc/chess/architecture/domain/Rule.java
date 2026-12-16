package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.game.Move;

public interface Rule {
    boolean isLegal(Move move);
}
