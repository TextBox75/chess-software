package software.ulpgc.chess.frontend.architecture.usecase;

import software.ulpgc.chess.frontend.architecture.model.Room;
import software.ulpgc.chess.frontend.architecture.ports.ChessService;

public record FindRoom(ChessService service) implements UseCase<Room, String> {
    @Override
    public Room execute(String code) {
        return service.findRoom(code);
    }
}
