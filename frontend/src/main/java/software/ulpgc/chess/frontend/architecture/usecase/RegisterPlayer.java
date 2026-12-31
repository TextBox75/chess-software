package software.ulpgc.chess.frontend.architecture.usecase;

import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.ports.ChessService;

public record RegisterPlayer(ChessService service) implements UseCase<Player, String> {
    @Override
    public Player execute(String name) {
        if (name.isBlank()) throw new IllegalStateException("Escribe tu nombre para jugar.");
        return service.createPlayer(name.trim());
    }
}
