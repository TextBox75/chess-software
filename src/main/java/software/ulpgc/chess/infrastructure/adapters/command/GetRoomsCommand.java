package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.architecture.ports.Store;

import java.util.List;

public class GetRoomsCommand implements Command {

    private final Store<Room, String> roomStore;
    private final Context ctx;
    private final GenericSerializer serializer;

    public GetRoomsCommand(Store<Room, String> roomStore, Context ctx, GenericSerializer serializer) {
        this.roomStore = roomStore;
        this.ctx = ctx;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        List<Room> responses = roomStore.fetchAll();
        ctx.result(serializer.serialize(responses));
    }
}
