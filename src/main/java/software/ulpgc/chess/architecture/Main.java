package software.ulpgc.chess.architecture;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Deserializer;
import software.ulpgc.chess.architecture.ports.Serializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.infrastructure.adapters.api.ChessServer;
import software.ulpgc.chess.infrastructure.adapters.serialization.JsonDeserializer;
import software.ulpgc.chess.infrastructure.adapters.serialization.JsonSerializer;
import software.ulpgc.chess.infrastructure.adapters.persistance.*;

import java.nio.file.Path;

public class Main {

    // TODO: promociones
    // TODO: podemos cargar en una lista las acciones a correr a initializeSchema?
    // TODO: podría chess server encargarse de inicializar la base de datos?
    // TODO: podemos aplicar dry en playerStore y roomStore

    public static void main() {
        SqliteDatabase database = new SqliteDatabase(Path.of("data/chess.db"));

        Serializer serializer = new JsonSerializer();
        Deserializer deserializer = new JsonDeserializer();

        Store<Player, Integer> playerStore = new SqlitePlayerStore(database);
        Store<Room, String> roomStore = new SqliteRoomStore(database, playerStore, serializer, deserializer);

        new ChessServer(roomStore, playerStore, serializer, deserializer).start(7070);
    }
}