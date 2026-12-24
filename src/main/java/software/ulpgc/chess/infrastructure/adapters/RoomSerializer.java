package software.ulpgc.chess.infrastructure.adapters;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.model.room.RoomDto;
import software.ulpgc.chess.architecture.ports.Serializer;

import java.util.List;

public class RoomSerializer implements Serializer<Room, RoomDto> {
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
