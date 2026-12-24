package software.ulpgc.chess.architecture.model.game;

import java.util.List;

public record GameDto(
        String turn,
        String status,
        List<Move> moves
) { }
