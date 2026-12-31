package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import software.ulpgc.chess.frontend.architecture.model.Game;
import software.ulpgc.chess.frontend.architecture.model.Piece;
import software.ulpgc.chess.frontend.architecture.model.Room;
import software.ulpgc.chess.frontend.architecture.model.Side;

import java.util.Optional;

public class Texts {
    public static String nameOf(Side side) {
        return side == Side.WHITE ? "blancas" : "negras";
    }

    public static String nameOf(Piece piece) {
        return switch (piece.type()) {
            case KING -> "Rey";
            case QUEEN -> "Dama";
            case ROOK -> "Torre";
            case BISHOP -> "Alfil";
            case KNIGHT -> "Caballo";
            case PAWN -> "Peón";
        };
    }

    public static String resultOf(Game game) {
        String winner = game.winner().map(Texts::nameOf).orElse("");
        return switch (game.status()) {
            case CHECKMATE -> "Jaque mate. Ganan " + winner + ".";
            case RESIGNED -> "Abandono. Ganan " + winner + ".";
            case STALEMATE -> "Tablas por rey ahogado.";
            case ACTIVE, CHECK -> "Partida en curso.";
        };
    }

    public static String describe(Room room) {
        if (room.isWaiting()) return "La ha creado " + room.whitePlayer().name();
        int count = room.game().moves().size();
        String moves = count == 1 ? "1 movimiento" : count + " movimientos";
        String players = room.playerName(Side.WHITE) + " contra " + room.playerName(Side.BLACK);
        return room.isFinished()
                ? players + ", " + score(room.game().winner()) + ", " + moves
                : players + ", " + moves;
    }

    private static String score(Optional<Side> winner) {
        return winner.map(side -> side == Side.WHITE ? "1-0" : "0-1").orElse("½-½");
    }
}
