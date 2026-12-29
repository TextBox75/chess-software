package software.ulpgc.chess.infrastructure.adapters.persistance;

import software.ulpgc.chess.infrastructure.adapters.persistance.actions.Action;
import software.ulpgc.chess.infrastructure.adapters.persistance.queries.Query;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

public class SqliteDatabase {
    private final String url;
    private final List<Action> actions;

    public SqliteDatabase(Path dbPath, List<Action> initialActions) {
        this.actions = initialActions;

        try {
            if (dbPath.getParent() != null) {
                Files.createDirectories(dbPath.getParent());
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear el directorio de la base de datos", e);
        }
        this.url = "jdbc:sqlite:" + dbPath;
        initialize();
    }

    private void initialize() {
        actions.forEach(this::execute);
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    public void execute(Action action) {
        try (Connection conn = getConnection()) {
            action.execute(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error ejecutando acción SQL", e);
        }
    }

    public <T> T query(Query<T> query) {
        try (Connection conn = getConnection()) {
            return query.execute(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Error ejecutando consulta SQL", e);
        }
    }
}
