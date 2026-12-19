package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.AttackDetector;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;

public class ValidMoveRule implements Rule {

    private final Position position;
    private final AttackDetector attackDetector;

    public ValidMoveRule(Position position, AttackDetector attackDetector) {
        this.position = position;
        this.attackDetector = attackDetector;
    }

    @Override
    public boolean isLegal(Move move) {
        return !this.attackDetector.isInCheck(this.position, this.position.state().side());
    }
}
