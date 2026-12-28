package software.ulpgc.chess.infrastructure.adapters.mapping;

public record RoomDto(
        String name,
        String code,
        String status,
        int whitePlayer,
        int blackPlayer
) { }
