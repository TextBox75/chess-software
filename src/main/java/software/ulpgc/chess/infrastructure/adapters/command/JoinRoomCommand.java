package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.infrastructure.adapters.api.request.JoinRoomRequest;
import software.ulpgc.chess.architecture.ports.GenericDeserializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.architecture.usecase.JoinRoomUseCase;

public class JoinRoomCommand implements Command {
    private final Context ctx;
    private final Store<Room, String> roomStore;
    private final Store<Player, String> playerStore;
    private final GenericDeserializer deserializer;

    public JoinRoomCommand(Store<Room, String> roomStore, Store<Player, String> playerStore, Context ctx, GenericDeserializer deserializer) {
        this.ctx = ctx;
        this.roomStore = roomStore;
        this.playerStore = playerStore;
        this.deserializer = deserializer;
    }

    @Override
    public void execute() {
        JoinRoomRequest body = deserializer.deserialize(ctx.body(), JoinRoomRequest.class);
        String code = ctx.pathParam("code");
        JoinRoomUseCase.JoinRoomInput input = new JoinRoomUseCase.JoinRoomInput(code, body.playerId());
        new JoinRoomUseCase(roomStore, playerStore).execute(input);
    }
}
