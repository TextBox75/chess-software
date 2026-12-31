package software.ulpgc.chess.infrastructure.adapters.mapping;

import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Mapper;

import java.util.List;

public class RoomToDtoMapper implements Mapper<RoomDto, Room> {
    private final Mapper<GameDto, Game> gameToDtoMapper;

    public RoomToDtoMapper(Mapper<GameDto, Game> gameToDtoMapper) {
        this.gameToDtoMapper = gameToDtoMapper;
    }

    @Override
    public RoomDto map(Room room) {
        return new RoomDto(
                room.name(),
                room.code(),
                room.status().toString(),
                room.whitePlayer(),
                room.blackPlayer().orElse(null),
                gameToDtoMapper.map(room.game())
        );
    }

    @Override
    public List<RoomDto> mapAll(List<Room> rooms) {
        return rooms.stream().map(this::map).toList();
    }
}