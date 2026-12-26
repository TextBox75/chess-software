package software.ulpgc.chess.infrastructure.adapters.persistance.actions;

import software.ulpgc.chess.architecture.ports.Action;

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

    private final Connection conn;

    public CreatePlayerTableAction(Connection conn) {
        this.conn = conn;
    }

    @Override
    public void execute() throws SQLException {
        Statement stmt = conn.createStatement();
        stmt.execute(SQL);
    }
}
