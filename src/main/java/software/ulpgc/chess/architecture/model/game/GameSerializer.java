package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.Serializer;

import java.util.List;

public class GameSerializer implements Serializer<Game, GameDto> {
    @Override
    public GameDto toDto(Game value) {
        return new GameDto(
                value.position().state().side().toString(),
                value.moveHistory()
        );
    }

    @Override
    public List<GameDto> toDtoAll(List<Game> value) {
        return value.stream()
                .map(this::toDto)
                .toList();
    }
}
