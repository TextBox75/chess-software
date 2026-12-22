package software.ulpgc.chess.architecture.model.room;

import software.ulpgc.chess.architecture.model.game.GameDto;

public record RoomDto(
        String name,
        String code,
        String status,
        String whitePlayer,
        String blackPlayer,
        GameDto game
) { }
