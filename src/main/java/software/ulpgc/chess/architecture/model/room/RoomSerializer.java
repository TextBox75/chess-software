package software.ulpgc.chess.architecture.model.room;

import software.ulpgc.chess.architecture.model.Serializer;
import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.game.GameDto;

import java.util.List;

public class RoomSerializer implements Serializer<Room, RoomDto> {

    private final Serializer<Game, GameDto> gameSerializer;

    public RoomSerializer(Serializer<Game, GameDto> gameSerializer) {
        this.gameSerializer = gameSerializer;
    }

    public RoomDto toDto(Room room) {
        return new RoomDto(
                room.name(),
                room.code(),
                room.status().toString(),
                room.whitePlayer().toString(),
                room.blackPlayer() == null ? "" : room.blackPlayer().toString(),
                room.game() == null ? null : gameSerializer.toDto(room.game())
        );
    }

    public List<RoomDto> toDtoAll(List<Room> rooms) {
        return rooms.stream()
                .map(this::toDto)
                .toList();
    }
}
