package software.ulpgc.chess.infrastructure.adapters.storage;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.ports.Store;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryPlayerStore implements Store<Player, Integer> {

    private final Map<Integer, Player> players = new HashMap<>();

    @Override
    public void save(Player player) {
        players.put(player.id(), player);
    }

    @Override
    public Optional<Player> fetch(Integer id) {
        return Optional.ofNullable(players.get(id));
    }

    @Override
    public List<Player> fetchAll() {
        return players.values().stream().toList();
    }
}
