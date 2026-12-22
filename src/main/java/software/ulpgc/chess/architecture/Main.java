package software.ulpgc.chess.architecture;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.architecture.model.game.GameSerializer;
import software.ulpgc.chess.architecture.model.room.*;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.architecture.usecase.CreateRoomRoomUseCase;
import software.ulpgc.chess.architecture.usecase.JoinRoomRoomUseCase;
import software.ulpgc.chess.architecture.usecase.RoomUseCase;
import software.ulpgc.chess.infrastructure.adapters.InMemoryRoomStore;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class Main {

    // TODO: HTTP

    // TODO: promociones (implementar bien, necesitamos interfaz)
    // TODO: reloj (se necesita un tick-update)

    private static RoomStore store = null;

    public static void main() {
        store = new InMemoryRoomStore();

        Player ply = new Player("pepito", 0);
        RoomUseCase create = new CreateRoomRoomUseCase(store, "sala test", ply);
        create.execute();

        RoomUseCase join = new JoinRoomRoomUseCase(store, store.findByStatus(RoomStatus.WAITING).getFirst().code(), ply);
        join.execute();

        Javalin.create(Main::WebInit).start(7070);
    }

    public static void WebInit(JavalinConfig config) {

        // Convertir objetos a DTOs
        RoomSerializer serializer = new RoomSerializer(new GameSerializer());

        // poner como respuesta GET /rooms un json de los DTOs
        config.routes.get("/rooms", ctx -> {
            List<RoomDto> responses = serializer.toDtoAll(store.findAll());
            ctx.result(new Gson().newBuilder().setPrettyPrinting().create().toJson(responses));
        });

        // creamos una habitación en cuanto nos llega una petición para crear una
        config.routes.post("/rooms", ctx -> {
            CreateRoomRequest body = new Gson().fromJson(ctx.body(), CreateRoomRequest.class);
            new CreateRoomRoomUseCase(store, body.name(), new Player(body.name(), Integer.parseInt(body.id()))).execute();
            ctx.status(201);
        });
    }
}
