package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.usecase.CreateRoomRoomUseCase;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.architecture.usecase.JoinRoomRoomUseCase;
import software.ulpgc.chess.infrastructure.adapters.InMemoryRoomStore;

public class Main {

    // TODO: HTTP

    // TODO: promociones (implementar bien, necesitamos interfaz)
    // TODO: reloj (se necesita un tick-update)

    static void main() {
        Player white = new Player(0);

        RoomStore store = new InMemoryRoomStore();
        CreateRoomRoomUseCase create = new CreateRoomRoomUseCase(store, white);

        Room room = create.execute();
        create.execute();
        create.execute();

        JoinRoomRoomUseCase join = new JoinRoomRoomUseCase(store, room.code(), white);
        join.execute();
    }

    //Javalin.create(Main::init).start(8080);
    /*private static void init(JavalinConfig config) {
        config.routes.get("/", c->execute(c, new RetrieveGameOperation(new FileGameStore(new File("games")))));
        config.routes.put("/", c->execute(c, new UpdateGameOperation()));
        config.routes.post("/", c->execute(c, new CreateGameOperation()));
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = operation.execute(new JavalinContextInput(context));
        context.result(output.result());
        context.status(output.status());
    }*/
}
