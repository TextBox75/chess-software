package software.ulpgc.chess.infrastructure.adapters.mapping;

import software.ulpgc.chess.architecture.model.room.Player;

public record RoomDto(
        String name,
        String code,
        String status,
        Player whitePlayer,
        Player blackPlayer,
        GameDto game
) { }