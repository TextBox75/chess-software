package software.ulpgc.chess.architecture;

import software.ulpgc.chess.infrastructure.adapters.api.ChessServer;
import software.ulpgc.chess.infrastructure.adapters.serialization.JsonDeserializer;
import software.ulpgc.chess.infrastructure.adapters.serialization.JsonSerializer;
import software.ulpgc.chess.infrastructure.adapters.storage.InMemoryPlayerStore;
import software.ulpgc.chess.infrastructure.adapters.storage.InMemoryRoomStore;

public class Main {

    // TODO: promociones
    // TODO: persistencia

    public static void main() {
        ChessServer server = new ChessServer(
                new InMemoryRoomStore(),
                new InMemoryPlayerStore(),
                new JsonSerializer(),
                new JsonDeserializer()
        );

        server.start(7070);
    }
}
