package software.ulpgc.chess.infrastructure.adapters.mapping;

import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.ports.ClassSerializer;
import software.ulpgc.chess.architecture.ports.Mapper;

import java.util.List;
import java.util.Optional;

import static software.ulpgc.chess.architecture.model.board.Side.WHITE;
import static software.ulpgc.chess.architecture.model.room.RoomStatus.PLAYING;

public class GameToDtoMapper implements Mapper<GameDto, Game> {

    private final ClassSerializer<Position> serializer;

    public GameToDtoMapper(ClassSerializer<Position> serializer) {
        this.serializer = serializer;
    }

    @Override
    public GameDto map(Game value) {
        return new GameDto(
                value.position().state().side().toString(),
                value.status().toString(),
                serializer.serialize(value.position()),
                value.moves(),
                value.winner().isEmpty() ? "" : value.winner().get().toString()
        );
    }

    @Override
    public List<GameDto> mapAll(List<Game> value) {
        return value.stream()
                .map(this::map)
                .toList();
    }
}
