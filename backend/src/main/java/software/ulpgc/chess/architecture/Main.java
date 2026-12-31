package software.ulpgc.chess.architecture;

import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.*;
import software.ulpgc.chess.infrastructure.adapters.api.ChessServer;
import software.ulpgc.chess.infrastructure.adapters.mapping.*;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.CreatePlayerTableAction;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.CreateRoomTableAction;
import software.ulpgc.chess.infrastructure.adapters.serialization.*;
import software.ulpgc.chess.infrastructure.adapters.persistance.*;

import java.nio.file.Path;
import java.sql.ResultSet;
import java.util.List;

public class Main {

    public static void main() {
        SqliteDatabase database = new SqliteDatabase(
                Path.of("data/chess.db"),
                List.of(new CreatePlayerTableAction(),
                        new CreateRoomTableAction()
                )
        );

        GenericSerializer serializer = new JsonSerializer();
        GenericDeserializer deserializer = new JsonDeserializer();

        ClassSerializer<Position> fenSerializer = new FenPositionSerializer(
                new FenBoardSerializer(),
                new FenCastlingSerializer());

        ClassDeserializer<Position> fenDeserializer = new FenPositionDeserializer(
                new FenBoardDeserializer(),
                new FenCastlingDeserializer()
        );

        Mapper<GameDto, Game> gameToDtoMapper = new GameToDtoMapper(fenSerializer);
        Mapper<Game, GameDto> dtoToGameMapper = new DtoToGameMapper(fenDeserializer);
        Mapper<RoomDto, Room> roomToDtoMapper = new RoomToDtoMapper(gameToDtoMapper);

        Store<Player, String> playerStore = new SqlitePlayerStore(database);
        Mapper<Room, ResultSet> sqlToRoomMapper = new SqlToRoomMapper(deserializer, playerStore, dtoToGameMapper);

        Store<Room, String> roomStore = new SqliteRoomStore(
                database,
                serializer,
                gameToDtoMapper,
                sqlToRoomMapper
        );

        new ChessServer(
                roomStore,
                playerStore,
                serializer,
                deserializer,
                roomToDtoMapper
        ).start(7070);
    }
}