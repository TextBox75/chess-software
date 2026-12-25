package software.ulpgc.chess.infrastructure.adapters.mapping;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Mapper;

import java.util.List;

public class RoomMapper implements Mapper<Room, RoomDto> {
    public RoomDto toDto(Room room) {
        return new RoomDto(
                room.name(),
                room.code(),
                room.status().toString(),
                room.whitePlayer().toString(),
                room.blackPlayer() == null ? "" : room.blackPlayer().toString()
        );
    }

    public List<RoomDto> toDtoAll(List<Room> rooms) {
        return rooms.stream()
                .map(this::toDto)
                .toList();
    }
}
