package software.ulpgc.chess.architecture.model.room;

import software.ulpgc.chess.architecture.domain.CodeGenerator;
import software.ulpgc.chess.architecture.model.game.Game;

import java.util.Optional;

import static software.ulpgc.chess.architecture.model.room.RoomStatus.*;

public record Room(
        String name,
        String code,
        RoomStatus status,
        Player whitePlayer,
        Optional<Player> blackPlayer,
        Optional<Game> game
)
{
    public static Room initial(String name, Player player) {
        return new Room(
                name,
                CodeGenerator.generate(),
                WAITING,
                player,
                Optional.empty(),
                Optional.empty()
        );
    }
}