package software.ulpgc.chess.infrastructure.adapters.persistance;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Deserializer;
import software.ulpgc.chess.architecture.ports.Serializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.SaveRoomAction;
import software.ulpgc.chess.infrastructure.adapters.persistance.queries.FetchAllRoomsQuery;
import software.ulpgc.chess.infrastructure.adapters.persistance.queries.FetchRoomQuery;

import java.sql.*;
import java.util.List;
import java.util.Optional;

public class SqliteRoomStore implements Store<Room, String> {
    private final SqliteDatabase database;
    private final Store<Player, Integer> playerStore;
    private final Serializer serializer;
    private final Deserializer deserializer;

    public SqliteRoomStore(SqliteDatabase database, Store<Player, Integer> playerStore, Serializer serializer, Deserializer deserializer) {
        this.database = database;
        this.playerStore = playerStore;
        this.serializer = serializer;
        this.deserializer = deserializer;
    }

    @Override
    public void save(Room room) {
        try {
            new SaveRoomAction(database.getConnection(), room, serializer);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Room> fetch(String id) {
        try {
            return new FetchRoomQuery(database.getConnection(), id, deserializer, playerStore).execute();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Room> fetchAll() {
        try {
            return new FetchAllRoomsQuery(database.getConnection(), deserializer, playerStore).execute();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
