package software.ulpgc.chess.architecture.model.deserialization;

import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.model.game.State;

public class FenPositionDeserializer {
    private final FenBoardDeserializer boardDeserializer = new FenBoardDeserializer();
    private final FenStateDeserializer stateDeserializer = new FenStateDeserializer();

    public Position deserialize(String fen) {
        String[] fields = fen.split(" ");
        Board board = boardDeserializer.deserialize(fields[0]);
        State state = stateDeserializer.deserialize(fields[1], fields[2], fields[3]);
        return new Position(board, state);
    }
}