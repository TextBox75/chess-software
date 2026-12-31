package software.ulpgc.chess.infrastructure.adapters.mapping;

import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.game.GameStatus;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.ports.ClassDeserializer;
import software.ulpgc.chess.architecture.ports.Mapper;

import java.util.List;
import java.util.Optional;

public class DtoToGameMapper implements Mapper<Game, GameDto> {

    private final ClassDeserializer<Position> deserializer;

    public DtoToGameMapper(ClassDeserializer<Position> deserializer) {
        this.deserializer = deserializer;
    }

    @Override
    public Game map(GameDto value) {
        return new Game(
                deserializer.deserialize(value.fenPosition()),
                GameStatus.valueOf(value.status()),
                value.moves().stream().map(this::map).toList(),
                value.winner().isEmpty() ? Optional.empty() : Optional.of(Side.valueOf(value.winner()))
        );
    }

    private Move map(MoveDto move) {
        return new Move(move.from(), move.to(), Optional.ofNullable(move.promotion()));
    }

    @Override
    public List<Game> mapAll(List<GameDto> value) {
        return value.stream().map(this::map).toList();
    }
}
