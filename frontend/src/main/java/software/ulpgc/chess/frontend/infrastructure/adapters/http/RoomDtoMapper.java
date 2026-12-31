package software.ulpgc.chess.frontend.infrastructure.adapters.http;

import software.ulpgc.chess.frontend.architecture.model.*;
import software.ulpgc.chess.frontend.infrastructure.adapters.http.dto.GameDto;
import software.ulpgc.chess.frontend.infrastructure.adapters.http.dto.MoveDto;
import software.ulpgc.chess.frontend.infrastructure.adapters.http.dto.MoveDto.SquareDto;
import software.ulpgc.chess.frontend.infrastructure.adapters.http.dto.RoomDto;

import java.util.Optional;

public class RoomDtoMapper {
    public Room map(RoomDto dto) {
        return new Room(
                dto.name(),
                dto.code(),
                RoomStatus.valueOf(dto.status()),
                dto.whitePlayer(),
                Optional.ofNullable(dto.blackPlayer()),
                map(dto.game())
        );
    }

    private Game map(GameDto dto) {
        return new Game(
                Position.fromFen(dto.fenPosition()),
                GameStatus.valueOf(dto.status()),
                dto.moves().stream().map(this::map).toList(),
                Optional.ofNullable(dto.winner()).filter(winner -> !winner.isEmpty()).map(Side::valueOf)
        );
    }

    private Move map(MoveDto dto) {
        return new Move(map(dto.from()), map(dto.to()), Optional.ofNullable(dto.promotion()).map(this::pieceNamed));
    }

    private Square map(SquareDto dto) {
        return Square.of(dto.file().toLowerCase() + dto.rank().substring(1));
    }

    private Piece pieceNamed(String name) {
        Side side = name.startsWith("White") ? Side.WHITE : Side.BLACK;
        return new Piece(PieceType.valueOf(name.substring(5).toUpperCase()), side);
    }
}
