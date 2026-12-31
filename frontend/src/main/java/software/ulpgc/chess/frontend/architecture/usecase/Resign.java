package software.ulpgc.chess.frontend.architecture.usecase;

import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.Room;
import software.ulpgc.chess.frontend.architecture.ports.ChessService;

public record Resign(ChessService service) implements UseCase<Room, Resign.ResignInput> {
    public record ResignInput(String code, Player player) { }

    @Override
    public Room execute(ResignInput input) {
        service.resign(input.code(), input.player().id());
        return service.findRoom(input.code());
    }
}
