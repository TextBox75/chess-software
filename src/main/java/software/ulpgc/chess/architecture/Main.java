package software.ulpgc.chess.architecture;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.infrastructure.adapters.command.CreatePlayerCommand;
import software.ulpgc.chess.infrastructure.adapters.command.CreateRoomCommand;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.infrastructure.adapters.GameSerializer;
import software.ulpgc.chess.architecture.model.room.*;
import software.ulpgc.chess.architecture.model.room.request.JoinRoomRequest;
import software.ulpgc.chess.architecture.model.room.request.PlayRequest;
import software.ulpgc.chess.architecture.usecase.JoinRoomUseCase;
import software.ulpgc.chess.architecture.usecase.PlayUseCase;
import software.ulpgc.chess.infrastructure.adapters.InMemoryPlayerStore;
import software.ulpgc.chess.infrastructure.adapters.InMemoryRoomStore;
import software.ulpgc.chess.infrastructure.adapters.RoomSerializer;

import java.util.List;

public class Main {

    // TODO: promociones (implementar bien, necesitamos interfaz)
    // TODO: reloj (se necesita un tick-update)

    private static Store roomStore;
    private static Store playerStore;
    private static Gson gson;

    public static void main() {
        roomStore = new InMemoryRoomStore();
        playerStore = new InMemoryPlayerStore();
        gson = new Gson().newBuilder().setPrettyPrinting().create();
        Javalin.create(Main::WebInit).start(7070);
    }

    public static void WebInit(JavalinConfig config) {
        RoomSerializer rSerializer = new RoomSerializer();
        GameSerializer gSerializer = new GameSerializer();

        // TODO: desplazar los ficheros a los dominios correctos
        // TODO: hacer use cases pa todo

        config.routes.post("/rooms", ctx -> new CreateRoomCommand(roomStore, playerStore, ctx));

        config.routes.post("/rooms/{code}/join", ctx -> {
            JoinRoomRequest body = gson.fromJson(ctx.body(), JoinRoomRequest.class);
            String code = ctx.pathParam("code");
            roomStore.fetch(code).ifPresentOrElse(
                    r -> new JoinRoomUseCase(roomStore, playerStore, code, body.id()).execute(),
                    () -> {}
            );
        });

        config.routes.post("/players", ctx -> new CreatePlayerCommand(playerStore, ctx));

        config.routes.post("/rooms/{code}/play", ctx -> {
            PlayRequest body = gson.fromJson(ctx.body(), PlayRequest.class);
            String code = ctx.pathParam("code");
            roomStore.fetch(code).ifPresentOrElse(
                    r -> new PlayUseCase(
                            roomStore,
                            playerStore,
                            body.id(),
                            code,
                            Square.of(body.from()),
                            Square.of(body.to()))
                            .execute(),
                    () -> {
                        System.out.println("room not found");
                    }
            );
        });

        config.routes.get("/rooms", ctx -> {
            List<RoomDto> responses = rSerializer.toDtoAll(roomStore.fetchAll());
            ctx.result(new Gson().newBuilder().setPrettyPrinting().create().toJson(responses));
        });

        config.routes.get("/rooms/{code}", ctx -> {
            String code = ctx.pathParam("code");
            roomStore.fetch(code).ifPresentOrElse(
                    r -> ctx.result(gson.toJson(gSerializer.toDto(r.game()))),
                    () -> {}
            );
        });

        config.routes.get("/players", ctx -> {
            ctx.result(new Gson().newBuilder().setPrettyPrinting().create().toJson(playerStore.fetchAll()));
        });
    }
}
