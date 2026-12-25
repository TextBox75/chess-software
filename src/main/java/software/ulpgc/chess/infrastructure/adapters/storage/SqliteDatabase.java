package software.ulpgc.chess.infrastructure.adapters.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class SqliteDatabase {
    private final String url;

    public SqliteDatabase(Path dbPath) {
        try {
            if (dbPath.getParent() != null) {
                Files.createDirectories(dbPath.getParent());
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear el directorio de la base de datos", e);
        }
        this.url = "jdbc:sqlite:" + dbPath;
        initializeSchema();
    }

    private void initializeSchema() {
        String createPlayers = """
                CREATE TABLE IF NOT EXISTS players (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL
                );
                """;

        String createRooms = """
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

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createPlayers);
            stmt.execute(createRooms);
        } catch (SQLException e) {
            throw new RuntimeException("Error inicializando el esquema SQLite", e);
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }
}
