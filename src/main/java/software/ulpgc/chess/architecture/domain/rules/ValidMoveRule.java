package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.AttackDetector;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;

public class ValidMoveRule implements Rule {

    private final Position position;

    public ValidMoveRule(Position position) {
        this.position = position;
    }

    @Override
    public boolean isLegal(Move move) {
        Position nextPosition = position.next(move);
        return !new AttackDetector(nextPosition).isInCheck(this.position.state().side());
    }
}
