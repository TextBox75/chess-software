package software.ulpgc.chess.infrastructure.adapters.persistance.actions;

import java.sql.Connection;
import java.sql.SQLException;

public interface Action {
    void execute(Connection conn) throws SQLException;
}
