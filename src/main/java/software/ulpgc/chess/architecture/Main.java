package software.ulpgc.chess.architecture;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.infrastructure.adapters.GameSerializer;
import software.ulpgc.chess.architecture.model.room.*;
import software.ulpgc.chess.architecture.model.room.request.CreatePlayerRequest;
import software.ulpgc.chess.architecture.model.room.request.CreateRoomRequest;
import software.ulpgc.chess.architecture.model.room.request.JoinRoomRequest;
import software.ulpgc.chess.architecture.model.room.request.PlayRequest;
import software.ulpgc.chess.architecture.ports.PlayerStore;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.architecture.usecase.CreatePlayerUseCase;
import software.ulpgc.chess.architecture.usecase.CreateRoomUseCase;
import software.ulpgc.chess.architecture.usecase.JoinRoomUseCase;
import software.ulpgc.chess.architecture.usecase.PlayUseCase;
import software.ulpgc.chess.infrastructure.adapters.InMemoryPlayerStore;
import software.ulpgc.chess.infrastructure.adapters.InMemoryRoomStore;

import java.util.List;

public class Main {

    // TODO: EnPassant check
    // TODO: game depende de dominio
    // TODO: valid move rule ya no existe

    // TODO: promociones (implementar bien, necesitamos interfaz)
    // TODO: reloj (se necesita un tick-update)

    private static RoomStore rStore;
    private static PlayerStore pStore;
    private static Gson gson;

    public static void main() {
        rStore = new InMemoryRoomStore();
        pStore = new InMemoryPlayerStore();
        gson = new Gson().newBuilder().setPrettyPrinting().create();
        Javalin.create(Main::WebInit).start(7070);
    }

    public static void WebInit(JavalinConfig config) {
        RoomSerializer rSerializer = new RoomSerializer();
        GameSerializer gSerializer = new GameSerializer();

        // TODO: hacer use cases pa todo

        config.routes.post("/rooms", ctx -> {
            CreateRoomRequest body = gson.fromJson(ctx.body(), CreateRoomRequest.class);
            new CreateRoomUseCase(rStore, pStore, body.name(), body.id()).execute();
        });

        config.routes.post("/rooms/{code}/join", ctx -> {
            JoinRoomRequest body = gson.fromJson(ctx.body(), JoinRoomRequest.class);
            String code = ctx.pathParam("code");
            rStore.findByCode(code).ifPresentOrElse(
                    r -> new JoinRoomUseCase(rStore, pStore, code, body.id()).execute(),
                    () -> {}
            );
        });

        config.routes.post("/players", ctx -> {
            CreatePlayerRequest body = gson.fromJson(ctx.body(), CreatePlayerRequest.class);
            new CreatePlayerUseCase(pStore, body.name()).execute();
        });

        config.routes.post("/rooms/{code}/play", ctx -> {
            PlayRequest body = gson.fromJson(ctx.body(), PlayRequest.class);
            String code = ctx.pathParam("code");
            rStore.findByCode(code).ifPresentOrElse(
                    r -> new PlayUseCase(
                            rStore,
                            pStore,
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
            List<RoomDto> responses = rSerializer.toDtoAll(rStore.findAll());
            ctx.result(new Gson().newBuilder().setPrettyPrinting().create().toJson(responses));
        });

        config.routes.get("/rooms/{code}", ctx -> {
            String code = ctx.pathParam("code");
            rStore.findByCode(code).ifPresentOrElse(
                    r -> ctx.result(gson.toJson(gSerializer.toDto(r.game()))),
                    () -> {}
            );
        });

        config.routes.get("/players", ctx -> {
            ctx.result(new Gson().newBuilder().setPrettyPrinting().create().toJson(pStore.fetchAll()));
        });
    }
}
