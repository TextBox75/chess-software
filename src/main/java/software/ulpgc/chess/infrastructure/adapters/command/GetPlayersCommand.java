package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.ports.Command;
import software.ulpgc.chess.architecture.ports.Serializer;
import software.ulpgc.chess.architecture.ports.Store;

public class GetPlayersCommand implements Command {
    private final Context ctx;
    private final Store<Player, Integer> playerStore;
    private final Serializer serializer;

    public GetPlayersCommand(Store<Player, Integer> playerStore, Context ctx, Serializer serializer) {
        this.ctx = ctx;
        this.playerStore = playerStore;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        ctx.result(serializer.serialize(playerStore.fetchAll()));
    }
}
