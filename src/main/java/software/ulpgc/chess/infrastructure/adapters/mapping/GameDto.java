package software.ulpgc.chess.infrastructure.adapters.mapping;

import software.ulpgc.chess.architecture.model.game.Move;

import java.util.List;

public record GameDto(
        String turn,
        String status,
        String fenPosition,
        List<Move> moves,
        String winner
) { }
