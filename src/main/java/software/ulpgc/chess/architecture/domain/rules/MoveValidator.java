package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static software.ulpgc.chess.architecture.domain.Square.allSquares;

public final class MoveValidator {
    private final Position position;
    private final List<Rule> rules;

    public MoveValidator(Position position) {
        this.position = position;
        this.rules = createRulesFor(position);
    }

    private List<Rule> createRulesFor(Position position) {
        return List.of(
                new DifferentSquareRule(),
                new MovingPieceExistsRule(position),
                new OpponentCaptureRule(position),
                new PieceMovementRule(position)
        );
    }

    public boolean isLegal(Move move) {
        return rules.stream().allMatch(r->r.isLegal(move));
    }
}