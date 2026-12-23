package software.ulpgc.chess.architecture.model.room;

public record RoomDto(
        String name,
        String code,
        String status,
        String whitePlayer,
        String blackPlayer
) { }
