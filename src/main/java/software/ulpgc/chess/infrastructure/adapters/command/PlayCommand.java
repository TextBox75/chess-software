package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.infrastructure.adapters.api.request.PlayRequest;
import software.ulpgc.chess.architecture.ports.Command;
import software.ulpgc.chess.architecture.ports.Deserializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.architecture.usecase.PlayUseCase;

public class PlayCommand implements Command {

    private final Context ctx;
    private final Store<Room, String> roomStore;
    private final Store<Player, Integer> playerStore;
    private final Deserializer deserializer;

    public PlayCommand(Store<Room, String> roomStore, Store<Player, Integer> playerStore, Context ctx, Deserializer deserializer) {
        this.ctx = ctx;
        this.roomStore = roomStore;
        this.playerStore = playerStore;
        this.deserializer = deserializer;
    }

    @Override
    public void execute() {
        PlayRequest body = deserializer.deserialize(ctx.body(), PlayRequest.class);
        String code = ctx.pathParam("code");
        new PlayUseCase(
                roomStore,
                playerStore,
                Integer.parseInt(body.id()),
                code,
                Square.of(body.from()),
                Square.of(body.to()))
                .execute();
    }
}
