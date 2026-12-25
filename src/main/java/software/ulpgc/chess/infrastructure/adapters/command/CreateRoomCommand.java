package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.infrastructure.adapters.api.request.CreateRoomRequest;
import software.ulpgc.chess.architecture.ports.Command;
import software.ulpgc.chess.architecture.ports.Deserializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.architecture.usecase.CreateRoomUseCase;

public class CreateRoomCommand implements Command {
    private final Context ctx;
    private final Store<Room, String> roomStore;
    private final Store<Player, Integer> playerStore;
    private final Deserializer deserializer;

    public CreateRoomCommand(Store<Room, String> roomStore, Store<Player, Integer> playerStore, Context ctx, Deserializer deserializer) {
        this.ctx = ctx;
        this.roomStore = roomStore;
        this.playerStore = playerStore;
        this.deserializer = deserializer;
    }

    @Override
    public void execute() {
        CreateRoomRequest request = deserializer.deserialize(ctx.body(), CreateRoomRequest.class);
        new CreateRoomUseCase(this.roomStore, this.playerStore, request.name(), Integer.parseInt(request.id())).execute();
    }
}
