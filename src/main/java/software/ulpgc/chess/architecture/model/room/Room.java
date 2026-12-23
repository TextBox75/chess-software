package software.ulpgc.chess.architecture.model.room;

import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Game;

import static software.ulpgc.chess.architecture.model.room.RoomStatus.*;

public record Room(
        String name,
        String code,
        RoomStatus status,
        Player whitePlayer,
        Player blackPlayer,
        Game game
)
{
    public static Room initial(String name, Player player) {
        return new Room(
                name,
                CodeGenerator.generate(),
                WAITING,
                player,
                null,
                null
        );
    }

    public Room join(Player player) {
        if (this.status != WAITING) throw new IllegalStateException("La sala no está disponible para unirse.");
        return new Room(
                this.name,
                this.code,
                PLAYING,
                this.whitePlayer,
                player,
                Game.initial()
        );
    }

    public Room play(Square from, Square to) {
        Game nextGame = game.play(from, to);
        RoomStatus nextStatus = nextGame.isFinished() ? FINISHED : PLAYING;

        //System.out.println("hey what the fuck");
        //System.out.println(nextGame.position().state().side());

        return new Room(
                this.name,
                this.code,
                nextStatus,
                this.whitePlayer,
                this.blackPlayer,
                nextGame
        );

    }
}