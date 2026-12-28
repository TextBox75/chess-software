package software.ulpgc.chess.infrastructure.adapters.mapping;

import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.game.GameStatus;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.ports.ClassDeserializer;
import software.ulpgc.chess.architecture.ports.Mapper;

import java.util.List;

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
                value.moves()
        );
    }

    @Override
    public List<Game> mapAll(List<GameDto> value) {
        return value.stream().map(this::map).toList();
    }
}
