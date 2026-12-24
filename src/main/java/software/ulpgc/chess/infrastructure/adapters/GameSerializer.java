package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.game.GameDto;
import software.ulpgc.chess.architecture.ports.Serializer;

import java.util.List;

public class GameSerializer implements Serializer<Game, GameDto> {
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
