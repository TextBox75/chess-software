package software.ulpgc.chess.infrastructure;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.usecase.CreateRoomUseCase;
import software.ulpgc.chess.architecture.ports.RoomStore;
import software.ulpgc.chess.architecture.usecase.GetRoomUseCase;
import software.ulpgc.chess.infrastructure.adapters.InMemoryRoomStore;

public class Main {

    // TODO: promociones (implementar bien, necesitamos interfaz)
    // TODO: reloj (se necesita un tick-update)

    static void main() {
        Player white = new Player(0);

        RoomStore store = new InMemoryRoomStore();
        CreateRoomUseCase create = new CreateRoomUseCase(store);

        Room room = create.execute(white);
        create.execute(white);
        create.execute(white);

        GetRoomUseCase get = new GetRoomUseCase(store);
        System.out.println(get.available());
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
