package software.ulpgc.chess.infrastructure.adapters.persistance;

import software.ulpgc.chess.architecture.ports.Action;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.CreatePlayerTableAction;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.CreateRoomTableAction;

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
        try (Connection conn = getConnection()) {
            execute(new CreatePlayerTableAction(conn));
            execute(new CreateRoomTableAction(conn));
        } catch (SQLException e) {
            throw new RuntimeException("Error inicializando el esquema SQLite", e);
        }
    }

    private void execute(Action action) throws SQLException {
        action.execute();
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }
}
