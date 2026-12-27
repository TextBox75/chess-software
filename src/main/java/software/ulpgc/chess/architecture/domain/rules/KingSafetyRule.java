package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.AttackDetector;
import software.ulpgc.chess.architecture.domain.PositionUpdater;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;

public class KingSafetyRule implements Rule {

    private final Position position;
    private final PositionUpdater positionUpdater;

    public KingSafetyRule(Position position, PositionUpdater positionUpdater) {
        this.position = position;
        this.positionUpdater = positionUpdater;
    }

    @Override
    public boolean isLegal(Move move) {
        Side currentSide = position.state().side();
        Position nextPosition = positionUpdater.next(move);
        return !new AttackDetector(nextPosition).isInCheck(currentSide);
    }
}
