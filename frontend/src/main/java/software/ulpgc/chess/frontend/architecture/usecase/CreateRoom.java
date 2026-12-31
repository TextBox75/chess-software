package software.ulpgc.chess.frontend.architecture.usecase;

import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.Room;
import software.ulpgc.chess.frontend.architecture.ports.ChessService;

public record CreateRoom(ChessService service) implements UseCase<Room, CreateRoom.CreateRoomInput> {
    public record CreateRoomInput(String name, Player player) { }

    @Override
    public Room execute(CreateRoomInput input) {
        if (input.name().isBlank()) throw new IllegalStateException("Ponle un nombre a la sala.");
        return service.createRoom(input.name().trim(), input.player().id());
    }
}
