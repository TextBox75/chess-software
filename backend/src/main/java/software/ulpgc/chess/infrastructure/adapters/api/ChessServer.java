package software.ulpgc.chess.infrastructure.adapters.api;

import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Mapper;
import software.ulpgc.chess.infrastructure.adapters.command.Command;
import software.ulpgc.chess.architecture.ports.GenericDeserializer;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.infrastructure.adapters.command.*;
import software.ulpgc.chess.infrastructure.adapters.mapping.RoomDto;

public class ChessServer {
    private final Store<Room, String> roomStore;
    private final Store<Player, String> playerStore;
    private final GenericSerializer serializer;
    private final GenericDeserializer deserializer;
    private final Mapper<RoomDto, Room> roomToDtoMapper;

    public ChessServer(Store<Room, String> roomStore, Store<Player, String> playerStore, GenericSerializer serializer, GenericDeserializer deserializer, Mapper<RoomDto, Room> roomToDtoMapper) {
        this.roomStore = roomStore;
        this.playerStore = playerStore;
        this.serializer = serializer;
        this.deserializer = deserializer;
        this.roomToDtoMapper = roomToDtoMapper;
    }

    public void start(int port) {
        Javalin.create(config -> {
            registerRoutes(config);
            registerErrors(config);
        }).start(port);
    }

    private void registerRoutes(JavalinConfig config) {
        config.routes.post("/rooms", ctx -> execute(new CreateRoomCommand(roomStore, playerStore, ctx, deserializer, serializer, roomToDtoMapper)));
        config.routes.post("/rooms/{code}/join", ctx -> execute(new JoinRoomCommand(roomStore, playerStore, ctx, deserializer)));
        config.routes.post("/players", ctx -> execute(new CreatePlayerCommand(playerStore, ctx, deserializer, serializer)));
        config.routes.post("/rooms/{code}/play", ctx -> execute(new PlayCommand(roomStore, playerStore, ctx, deserializer)));
        config.routes.get("/rooms", ctx -> execute(new GetRoomsCommand(roomStore, ctx, serializer, roomToDtoMapper)));
        config.routes.get("/rooms/{code}", ctx -> execute(new GetRoomCommand(roomStore, ctx, serializer, roomToDtoMapper)));
        config.routes.get("/players", ctx -> execute(new GetPlayersCommand(playerStore, ctx, serializer)));
        config.routes.post("/rooms/{code}/resign", ctx -> execute(new ResignCommand(roomStore, ctx, playerStore, deserializer)));
    }

    private void registerErrors(JavalinConfig config) {
        config.routes.exception(IllegalArgumentException.class, (e, ctx) -> error(ctx, 400, e.getMessage()));
        config.routes.exception(IllegalStateException.class, (e, ctx) -> error(ctx, 409, e.getMessage()));
        config.routes.exception(JsonParseException.class, (e, ctx) -> error(ctx, 400, "El JSON no es válido"));
        config.routes.exception(NullPointerException.class, (e, ctx) -> error(ctx, 400, "Faltan datos en la petición"));
    }

    private void error(Context ctx, int status, String message) {
        ctx.status(status).result(serializer.serialize(new ErrorResponse(message)));
    }

    private void execute(Command command) {
        command.execute();
    }
}
