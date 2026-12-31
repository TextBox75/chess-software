package software.ulpgc.chess.frontend.infrastructure.adapters.http.dto;

import software.ulpgc.chess.frontend.architecture.model.Player;

public record RoomDto(String name, String code, String status, Player whitePlayer, Player blackPlayer, GameDto game) { }
