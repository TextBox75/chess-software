package software.ulpgc.chess.architecture.domain.updaters;

import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.model.game.State;

public interface StateUpdater {
    State update(State current, Position position, Move move);
}
