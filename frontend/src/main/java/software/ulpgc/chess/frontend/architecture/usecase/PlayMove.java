package software.ulpgc.chess.frontend.architecture.usecase;

import software.ulpgc.chess.frontend.architecture.model.Move;
import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.Room;
import software.ulpgc.chess.frontend.architecture.ports.ChessService;

public record PlayMove(ChessService service) implements UseCase<Room, PlayMove.PlayMoveInput> {
    public record PlayMoveInput(Room room, Player player, Move move) { }

    @Override
    public Room execute(PlayMoveInput input) {
        Room room = input.room();
        if (!room.isTurnOf(input.player())) throw new IllegalStateException("No es tu turno.");
        if (room.game().position().isPromotion(input.move()) && input.move().promotion().isEmpty()) {
            throw new IllegalStateException("Elige en qué pieza se convierte el peón.");
        }
        service.play(room.code(), input.player().id(), input.move());
        return service.findRoom(room.code());
    }
}
