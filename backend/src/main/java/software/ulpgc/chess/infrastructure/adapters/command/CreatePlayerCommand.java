package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.infrastructure.adapters.api.request.CreatePlayerRequest;
import software.ulpgc.chess.architecture.ports.GenericDeserializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.architecture.usecase.CreatePlayerUseCase;

public class CreatePlayerCommand implements Command {
    private final Context ctx;
    private final Store<Player, String> playerStore;
    private final GenericDeserializer deserializer;
    private final GenericSerializer serializer;

    public CreatePlayerCommand(Store<Player, String> playerStore, Context ctx, GenericDeserializer deserializer, GenericSerializer serializer) {
        this.ctx = ctx;
        this.playerStore = playerStore;
        this.deserializer = deserializer;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        CreatePlayerRequest request = deserializer.deserialize(ctx.body(), CreatePlayerRequest.class);
        CreatePlayerUseCase.CreatePlayerInput input = new CreatePlayerUseCase.CreatePlayerInput(request.name());
        Player player = new CreatePlayerUseCase(this.playerStore).execute(input);
        ctx.status(201).result(serializer.serialize(player));
    }
}
