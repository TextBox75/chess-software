package software.ulpgc.chess.infrastructure.adapters.mapping;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Mapper;

import java.util.List;

public class RoomToDtoMapper implements Mapper<RoomDto, Room> {
    public RoomDto map(Room room) {
        return new RoomDto(
                room.name(),
                room.code(),
                room.status().toString(),
                room.whitePlayer().id(),
                room.blackPlayer().isEmpty() ? -1 : room.blackPlayer().get().id()
        );
    }

    public List<RoomDto> mapAll(List<Room> rooms) {
        return rooms.stream()
                .map(this::map)
                .toList();
    }
}
