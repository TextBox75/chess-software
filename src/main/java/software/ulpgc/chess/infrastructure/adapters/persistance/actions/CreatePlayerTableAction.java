package software.ulpgc.chess.infrastructure.adapters.persistance.actions;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class CreatePlayerTableAction implements Action {
    private final static String SQL = """
                CREATE TABLE IF NOT EXISTS players (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL
                );
                """;

    @Override
    public void execute(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(SQL);
        }
    }
}
