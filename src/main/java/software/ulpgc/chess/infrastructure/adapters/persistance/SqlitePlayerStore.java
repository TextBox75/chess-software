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
        database.execute(new SavePlayerAction(player));
    }

    @Override
    public Optional<Player> fetch(Integer id) {
        return database.query(new FetchPlayerQuery(id));
    }

    @Override
    public List<Player> fetchAll() {
        return database.query(new FetchAllPlayersQuery());
    }
}
