package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.DifferentSquareRule;
import software.ulpgc.chess.architecture.domain.rules.MovingPieceExistsRule;
import software.ulpgc.chess.architecture.domain.rules.OpponentCaptureRule;
import software.ulpgc.chess.architecture.domain.rules.PieceMovementRule;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;

import java.util.List;

public final class MoveValidator {
    private final List<Rule> rules;

    public MoveValidator(Position position) {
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