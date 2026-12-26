package software.ulpgc.chess.infrastructure.adapters.persistance.queries;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.ports.Query;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class FetchPlayerQuery implements Query<Optional<Player>> {
    private final static String SQL = "SELECT * FROM players WHERE id = ?;";
    private final Connection conn;
    private final Integer id;

    public FetchPlayerQuery(Connection conn, Integer id) {
        this.conn = conn;
        this.id = id;
    }

    @Override
    public Optional<Player> execute() throws SQLException {
        PreparedStatement ps = conn.prepareStatement(SQL);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (!rs.next()) return Optional.empty();
        return Optional.of(new Player(
                rs.getString("name"),
                rs.getInt("id"))
        );
    }
}
