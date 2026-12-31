package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.ports.Store;

public record CreatePlayerUseCase(Store<Player, String> playerStore) implements UseCase<Player, CreatePlayerUseCase.CreatePlayerInput> {

    public record CreatePlayerInput(String name) {}

    @Override
    public Player execute(CreatePlayerInput input) {
        if (input.name() == null || input.name().isBlank()) {
            throw new IllegalArgumentException("El nombre del jugador es obligatorio");
        }

        Player player = Player.create(input.name);
        if (isPresent(player.id())) {
            throw new RuntimeException("Player " + player.id() + " already exists");
        }
        playerStore.save(player);
        return player;
    }

    public boolean isPresent(String id) {
        return playerStore.fetch(id).isPresent();
    }
}
