package software.ulpgc.chess.architecture.model.game;

import java.util.List;

public record GameDto(
        String turn,
        List<Move> moves
) { }
