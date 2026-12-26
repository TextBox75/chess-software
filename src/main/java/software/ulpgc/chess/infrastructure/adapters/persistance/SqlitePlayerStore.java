package software.ulpgc.chess.infrastructure.adapters.persistance;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.SavePlayerAction;
import software.ulpgc.chess.infrastructure.adapters.persistance.queries.FetchAllPlayersQuery;
import software.ulpgc.chess.infrastructure.adapters.persistance.queries.FetchPlayerQuery;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlitePlayerStore implements Store<Player, Integer> {
    private final SqliteDatabase database;

    public SqlitePlayerStore(SqliteDatabase database) {
        this.database = database;
    }

    @Override
    public void save(Player player) {
        try {
            new SavePlayerAction(database.getConnection(), player);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Player> fetch(Integer id) {
        try {
            return new FetchPlayerQuery(database.getConnection(), id).execute();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Player> fetchAll() {
        try {
            return new FetchAllPlayersQuery(database.getConnection()).execute();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
