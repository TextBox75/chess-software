package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.architecture.ports.Store;

public class GetPlayersCommand implements Command {
    private final Context ctx;
    private final Store<Player, Integer> playerStore;
    private final GenericSerializer serializer;

    public GetPlayersCommand(Store<Player, Integer> playerStore, Context ctx, GenericSerializer serializer) {
        this.ctx = ctx;
        this.playerStore = playerStore;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        ctx.result(serializer.serialize(playerStore.fetchAll()));
    }
}
