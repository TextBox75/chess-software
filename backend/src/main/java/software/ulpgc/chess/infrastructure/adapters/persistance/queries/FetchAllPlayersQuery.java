package software.ulpgc.chess.infrastructure.adapters.persistance.queries;

import software.ulpgc.chess.architecture.model.room.Player;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FetchAllPlayersQuery implements Query<List<Player>> {
    private final static String SQL = "SELECT id, name FROM players";
    @Override
    public List<Player> execute(Connection conn) throws SQLException {
        List<Player> players = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL)) {
            while (rs.next()) {
                players.add(new Player(rs.getString("name"), rs.getString("id")));
            }
        }
        return players;
    }
}
