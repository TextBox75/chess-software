package software.ulpgc.chess.infrastructure.adapters.mapping;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

public record MoveDto(
        Square from,
        Square to,
        Piece promotion
) { }
