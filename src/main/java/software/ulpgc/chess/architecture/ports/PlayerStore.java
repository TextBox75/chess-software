package software.ulpgc.chess.architecture.ports;

import software.ulpgc.chess.architecture.model.room.Player;

import java.util.List;
import java.util.Optional;

public interface PlayerStore {
    void save(Player player);
    Optional<Player> fetch(int id);
    List<Player> fetchAll();
}
