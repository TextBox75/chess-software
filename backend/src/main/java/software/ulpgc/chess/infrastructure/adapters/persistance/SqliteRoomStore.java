package software.ulpgc.chess.infrastructure.adapters.persistance;

import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.GenericDeserializer;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.architecture.ports.Mapper;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.infrastructure.adapters.mapping.*;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.SaveRoomAction;
import software.ulpgc.chess.infrastructure.adapters.persistance.queries.FetchAllRoomsQuery;
import software.ulpgc.chess.infrastructure.adapters.persistance.queries.FetchRoomQuery;

import java.sql.ResultSet;
import java.util.List;
import java.util.Optional;

public class SqliteRoomStore implements Store<Room, String> {
    private final SqliteDatabase database;
    private final GenericSerializer serializer;
    private final Mapper<GameDto, Game> gameToDtoMapper;
    private final Mapper<Room, ResultSet> sqlToRoomMapper;

    public SqliteRoomStore(SqliteDatabase database, GenericSerializer serializer, Mapper<GameDto, Game> gameToGameMapper, Mapper<Room, ResultSet> sqlToRoomMapper) {
        this.database = database;
        this.serializer = serializer;
        this.gameToDtoMapper = gameToGameMapper;
        this.sqlToRoomMapper = sqlToRoomMapper;
    }

    @Override
    public void save(Room room) {
        database.execute(new SaveRoomAction(
                room,
                serializer,
                gameToDtoMapper
        ));
    }

    @Override
    public Optional<Room> fetch(String id) {
        return database.query(new FetchRoomQuery(id, sqlToRoomMapper));
    }

    @Override
    public List<Room> fetchAll() {
        return database.query(new FetchAllRoomsQuery(sqlToRoomMapper));
    }
}
