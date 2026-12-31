package software.ulpgc.chess.infrastructure.adapters.persistance.actions;

import software.ulpgc.chess.architecture.model.room.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SavePlayerAction implements Action {
    private static final String SQL = """
            INSERT INTO players (id, name) VALUES (?, ?)
            ON CONFLICT(id) DO UPDATE SET name = excluded.name;
    """;

    private final Player player;

    public SavePlayerAction(Player player) {
        this.player = player;
    }

    @Override
    public void execute(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, player.id());
            ps.setString(2, player.name());
            ps.executeUpdate();
        }
    }
}
