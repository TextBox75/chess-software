package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Move;

public interface Rule {
    boolean isLegal(Move move);
}
