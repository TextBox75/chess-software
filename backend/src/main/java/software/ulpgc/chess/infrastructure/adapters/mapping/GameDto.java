package software.ulpgc.chess.infrastructure.adapters.mapping;

import java.util.List;

public record GameDto(
        String turn,
        String status,
        String fenPosition,
        List<MoveDto> moves,
        String winner
) { }
