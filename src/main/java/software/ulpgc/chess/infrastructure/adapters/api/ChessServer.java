package software.ulpgc.chess.infrastructure.adapters.api;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.infrastructure.adapters.command.Command;
import software.ulpgc.chess.architecture.ports.Deserializer;
import software.ulpgc.chess.architecture.ports.Serializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.infrastructure.adapters.command.*;

public class ChessServer {
    private final Store<Room, String> roomStore;
    private final Store<Player, Integer> playerStore;
    private final Serializer serializer;
    private final Deserializer deserializer;

    public ChessServer(Store<Room, String> roomStore, Store<Player, Integer> playerStore, Serializer serializer, Deserializer deserializer) {
        this.roomStore = roomStore;
        this.playerStore = playerStore;
        this.serializer = serializer;
        this.deserializer = deserializer;
    }

    public void start(int port) {
        Javalin.create(this::registerRoutes).start(port);
    }

    private void registerRoutes(JavalinConfig config) {
        config.routes.post("/rooms", ctx -> execute(new CreateRoomCommand(roomStore, playerStore, ctx, deserializer)));
        config.routes.post("/rooms/{code}/join", ctx -> execute(new JoinRoomCommand(roomStore, playerStore, ctx, deserializer)));
        config.routes.post("/players", ctx -> execute(new CreatePlayerCommand(playerStore, ctx, deserializer)));
        config.routes.post("/rooms/{code}/play", ctx -> execute(new PlayCommand(roomStore, playerStore, ctx, deserializer)));

        config.routes.get("/rooms", ctx -> execute(new GetRoomsCommand(roomStore, ctx, serializer)));
        config.routes.get("/rooms/{code}", ctx -> execute(new GetGameCommand(roomStore, ctx, serializer)));
        config.routes.get("/players", ctx -> execute(new GetPlayersCommand(playerStore, ctx, serializer)));
    }

    private void execute(Command command) {
        command.execute();
    }
}
