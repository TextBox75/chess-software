package software.ulpgc.chess.infrastructure.adapters.persistance.queries;

import software.ulpgc.chess.architecture.model.room.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class FetchPlayerQuery implements Query<Optional<Player>> {
    private final static String SQL = "SELECT * FROM players WHERE id = ?;";
    private final String id;

    public FetchPlayerQuery(String id) {
        this.id = id;
    }

    @Override
    public Optional<Player> execute(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new Player(
                        rs.getString("name"),
                        rs.getString("id")
                ));
            }
        }
    }
}
