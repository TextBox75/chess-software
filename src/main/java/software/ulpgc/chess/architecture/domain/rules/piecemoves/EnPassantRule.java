package software.ulpgc.chess.architecture.domain.rules.piecemoves;

import software.ulpgc.chess.architecture.domain.Move;
import software.ulpgc.chess.architecture.domain.Position;
import software.ulpgc.chess.architecture.domain.rules.Rule;

public class EnPassantRule implements Rule {
    private final Position position;

    public EnPassantRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        return false;
    }
}
