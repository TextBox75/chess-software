package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.ports.PlayerStore;

public record CreatePlayerUseCase(PlayerStore pStore, String name) implements PlayerUseCase {
    @Override
    public Player execute() {
        Player player = Player.create(name);
        if (isPresent(player.id())) {
            throw new RuntimeException("Player " + player.id() + " already exists");
        }
        pStore.save(player);
        return player;
    }

    public boolean isPresent(int id) {
        return pStore.fetch(id).isPresent();
    }
}
