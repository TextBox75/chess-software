package software.ulpgc.chess.infrastructure.adapters.mapping;

import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.ports.Mapper;

import java.util.List;

public class GameMapper implements Mapper<Game, GameDto> {
    @Override
    public GameDto toDto(Game value) {
        return new GameDto(
                value.position().state().side().toString(),
                value.status().toString(),
                value.moves()
        );
    }

    @Override
    public List<GameDto> toDtoAll(List<Game> value) {
        return value.stream()
                .map(this::toDto)
                .toList();
    }
}
