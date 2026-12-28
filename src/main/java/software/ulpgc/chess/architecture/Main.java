package software.ulpgc.chess.architecture;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.GenericDeserializer;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.infrastructure.adapters.api.ChessServer;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.CreatePlayerTableAction;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.CreateRoomTableAction;
import software.ulpgc.chess.infrastructure.adapters.serialization.JsonDeserializer;
import software.ulpgc.chess.infrastructure.adapters.serialization.JsonSerializer;
import software.ulpgc.chess.infrastructure.adapters.persistance.*;

import java.nio.file.Path;
import java.util.List;

public class Main {
    // TODO: front-end
    // TODO: promociones

    // TODO: Room DTO possible nulls
    // TODO: los use case deberían tener todos sus parámetros en constructor (y mirar los focken ifs)
    // TODO: los atributos deben ser interfaces o clases?
    // TODO: graciosísimo lo de instanciar un serializador/deserializador FEN

    public static void main() {
        SqliteDatabase database = new SqliteDatabase(
                Path.of("data/chess.db"),
                List.of(new CreatePlayerTableAction(),
                        new CreateRoomTableAction()
                )
        );

        GenericSerializer serializer = new JsonSerializer();
        GenericDeserializer deserializer = new JsonDeserializer();

        Store<Player, Integer> playerStore = new SqlitePlayerStore(database);
        Store<Room, String> roomStore = new SqliteRoomStore(database, playerStore, serializer, deserializer);

        new ChessServer(roomStore, playerStore, serializer, deserializer).start(7070);
    }
}