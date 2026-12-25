package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Command;
import software.ulpgc.chess.architecture.ports.Serializer;
import software.ulpgc.chess.architecture.ports.Store;

import java.util.Optional;

public class GetGameCommand implements Command {
    private final Context ctx;
    private final Store<Room, String> roomStore;
    private final Serializer serializer;

    public GetGameCommand(Store<Room, String> roomStore, Context ctx, Serializer serializer) {
        this.ctx = ctx;
        this.roomStore = roomStore;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        String code = ctx.pathParam("code");
        Optional<Room> room = roomStore.fetch(code);
        room.ifPresent(value -> ctx.result(serializer.serialize(value.game())));
    }
}
