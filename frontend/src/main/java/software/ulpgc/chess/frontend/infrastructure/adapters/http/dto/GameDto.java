package software.ulpgc.chess.frontend.infrastructure.adapters.http.dto;

import java.util.List;

public record GameDto(String status, String fenPosition, List<MoveDto> moves, String winner) { }
