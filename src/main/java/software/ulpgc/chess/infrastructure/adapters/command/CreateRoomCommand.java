package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.room.request.CreateRoomRequest;
import software.ulpgc.chess.architecture.ports.Command;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.architecture.usecase.CreateRoomUseCase;
import software.ulpgc.chess.infrastructure.adapters.JSONDeserializer;

public class CreateRoomCommand implements Command {
    private final Context ctx;
    private final Store roomStore;
    private final Store playerStore;

    public CreateRoomCommand(Store roomStore, Store playerStore, Context ctx) {
        this.ctx = ctx;
        this.roomStore = roomStore;
        this.playerStore = playerStore;
    }

    @Override
    public void execute() {
        CreateRoomRequest request = new JSONDeserializer().deserialize(ctx.body(), CreateRoomRequest.class);
        new CreateRoomUseCase(this.roomStore, this.playerStore, request.name(), Integer.parseInt(request.id())).execute();
    }
}
