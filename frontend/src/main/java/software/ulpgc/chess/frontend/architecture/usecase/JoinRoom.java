package software.ulpgc.chess.frontend.architecture.usecase;

import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.Room;
import software.ulpgc.chess.frontend.architecture.ports.ChessService;

public record JoinRoom(ChessService service) implements UseCase<Room, JoinRoom.JoinRoomInput> {
    public record JoinRoomInput(String code, Player player) { }

    @Override
    public Room execute(JoinRoomInput input) {
        String code = input.code().trim().toUpperCase();
        if (!code.matches("[A-Z]{4}")) {
            throw new IllegalStateException("El código son cuatro letras, por ejemplo KQRB.");
        }
        service.joinRoom(code, input.player().id());
        return service.findRoom(code);
    }
}
