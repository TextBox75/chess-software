package software.ulpgc.chess.infrastructure.adapters.serialization;

import software.ulpgc.chess.architecture.model.board.*;
import software.ulpgc.chess.architecture.model.game.*;
import software.ulpgc.chess.architecture.ports.ClassSerializer;

import java.util.Set;

public class FenPositionSerializer implements ClassSerializer<Position> {
    private final ClassSerializer<Board> boardSerializer;
    private final ClassSerializer<Set<CastlingRight>> castlingSerializer;

    public FenPositionSerializer(ClassSerializer<Board> boardSerializer,
                                 ClassSerializer<Set<CastlingRight>> castlingSerializer) {
        this.boardSerializer = boardSerializer;
        this.castlingSerializer = castlingSerializer;
    }

    @Override
    public String serialize(Position position) {
        return serialize(position,0);
    }

    private String serialize(Position position, int totalMovesPlayed) {
        State state = position.state();
        int halfmoveClock = 0;
        int fullmoveNumber = (totalMovesPlayed / 2) + 1;

        return String.join(" ",
                boardSerializer.serialize(position.board()),
                state.side() == Side.WHITE ? "w" : "b",
                castlingSerializer.serialize(state.castlingRights()),
                serializeEnPassant(state),
                String.valueOf(halfmoveClock),
                String.valueOf(fullmoveNumber)
        );
    }

    private String serializeEnPassant(State state) {
        return state.enPassantTarget()
                .map(s -> s.file().name().toLowerCase() + s.rank().name().substring(1))
                .orElse("-");
    }
}