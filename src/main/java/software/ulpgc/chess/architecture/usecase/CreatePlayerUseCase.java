package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.ports.Store;

public record CreatePlayerUseCase(Store<Player, Integer> playerStore, String name) implements UseCase<Player> {
    @Override
    public Player execute() {
        Player player = Player.create(name);
        if (isPresent(player.id())) {
            throw new RuntimeException("Player " + player.id() + " already exists");
        }
        playerStore.save(player);
        return player;
    }

    public boolean isPresent(int id) {
        return playerStore.fetch(id).isPresent();
    }
}
