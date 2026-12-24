package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.room.request.CreatePlayerRequest;
import software.ulpgc.chess.architecture.ports.Command;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.architecture.usecase.CreatePlayerUseCase;
import software.ulpgc.chess.infrastructure.adapters.JSONDeserializer;

public class CreatePlayerCommand implements Command {
    private final Context ctx;
    private final Store playerStore;

    public CreatePlayerCommand(Store playerStore, Context ctx) {
        this.ctx = ctx;
        this.playerStore = playerStore;
    }

    @Override
    public void execute() {
        CreatePlayerRequest request = new JSONDeserializer().deserialize(ctx.body(), CreatePlayerRequest.class);
        new CreatePlayerUseCase(this.playerStore, request.name()).execute();
    }
}
