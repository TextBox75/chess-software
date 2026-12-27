package software.ulpgc.chess.infrastructure.adapters.persistance.actions;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class CreateRoomTableAction implements Action {
    private final static String SQL = """
                CREATE TABLE IF NOT EXISTS rooms (
                    code TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    status TEXT NOT NULL,
                    white_player_id INTEGER,
                    black_player_id INTEGER,
                    game_json TEXT,
                    FOREIGN KEY (white_player_id) REFERENCES players(id),
                    FOREIGN KEY (black_player_id) REFERENCES players(id)
                );
                """;

    @Override
    public void execute(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(SQL);
        }
    }
}
