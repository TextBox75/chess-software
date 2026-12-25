package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.infrastructure.adapters.api.request.CreatePlayerRequest;
import software.ulpgc.chess.architecture.ports.Command;
import software.ulpgc.chess.architecture.ports.Deserializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.architecture.usecase.CreatePlayerUseCase;

public class CreatePlayerCommand implements Command {
    private final Context ctx;
    private final Store<Player, Integer> playerStore;
    private final Deserializer deserializer;

    public CreatePlayerCommand(Store<Player, Integer> playerStore, Context ctx, Deserializer deserializer) {
        this.ctx = ctx;
        this.playerStore = playerStore;
        this.deserializer = deserializer;
    }

    @Override
    public void execute() {
        CreatePlayerRequest request = deserializer.deserialize(ctx.body(), CreatePlayerRequest.class);
        new CreatePlayerUseCase(this.playerStore, request.name()).execute();
    }
}
