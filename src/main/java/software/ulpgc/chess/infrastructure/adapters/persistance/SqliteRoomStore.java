package software.ulpgc.chess.infrastructure.adapters.persistance;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.GenericDeserializer;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.infrastructure.adapters.mapping.DtoToGameMapper;
import software.ulpgc.chess.infrastructure.adapters.mapping.GameToDtoMapper;
import software.ulpgc.chess.infrastructure.adapters.mapping.RoomToDtoMapper;
import software.ulpgc.chess.infrastructure.adapters.mapping.SqlToRoomMapper;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.SaveRoomAction;
import software.ulpgc.chess.infrastructure.adapters.persistance.queries.FetchAllRoomsQuery;
import software.ulpgc.chess.infrastructure.adapters.persistance.queries.FetchRoomQuery;
import software.ulpgc.chess.infrastructure.adapters.serialization.*;

import java.util.List;
import java.util.Optional;

public class SqliteRoomStore implements Store<Room, String> {
    private final SqliteDatabase database;
    private final Store<Player, Integer> playerStore;
    private final GenericSerializer serializer;
    private final GenericDeserializer deserializer;

    public SqliteRoomStore(SqliteDatabase database, Store<Player, Integer> playerStore, GenericSerializer serializer, GenericDeserializer deserializer) {
        this.database = database;
        this.playerStore = playerStore;
        this.serializer = serializer;
        this.deserializer = deserializer;
    }

    @Override
    public void save(Room room) {
        database.execute(new SaveRoomAction(
                room,
                serializer,
                new RoomToDtoMapper(),
                new GameToDtoMapper(new FenPositionSerializer(new FenBoardSerializer(), new FenCastlingSerializer()))));
    }

    @Override
    public Optional<Room> fetch(String id) {
        return database.query(new FetchRoomQuery(id, new SqlToRoomMapper(
                deserializer,
                playerStore,
                new DtoToGameMapper(new FenPositionDeserializer(new FenBoardDeserializer(), new FenCastlingDeserializer()))
        )));
    }

    @Override
    public List<Room> fetchAll() {
        return database.query(new FetchAllRoomsQuery(new SqlToRoomMapper(
                deserializer,
                playerStore,
                new DtoToGameMapper(new FenPositionDeserializer(new FenBoardDeserializer(), new FenCastlingDeserializer()))
        )));
    }
}
