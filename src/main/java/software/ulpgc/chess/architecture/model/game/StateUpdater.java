package software.ulpgc.chess.architecture.model.game;

public interface StateUpdater {
    State update(State current, Position position, Move move);
}
