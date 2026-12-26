package software.ulpgc.chess.infrastructure.adapters.persistance.queries;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.ports.Query;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FetchAllPlayersQuery implements Query<List<Player>> {
    private final Connection conn;
    private final static String SQL = "SELECT id, name FROM players";

    public FetchAllPlayersQuery(Connection conn) {
        this.conn = conn;
    }

    @Override
    public List<Player> execute() throws SQLException {
        List<Player> players = new ArrayList<>();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(SQL);
        while (rs.next()) {
            players.add(new Player(rs.getString("name"), rs.getInt("id")));
        }
        return players;
    }
}
