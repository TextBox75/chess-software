package software.ulpgc.chess.frontend.architecture.ports;

import software.ulpgc.chess.frontend.architecture.model.Move;
import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.Room;

import java.util.List;

public interface ChessService {
    Player createPlayer(String name);

    Room createRoom(String name, String playerId);

    void joinRoom(String code, String playerId);

    List<Room> listRooms();

    Room findRoom(String code);

    void play(String code, String playerId, Move move);

    void resign(String code, String playerId);
}
