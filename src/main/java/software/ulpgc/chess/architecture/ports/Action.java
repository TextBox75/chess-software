package software.ulpgc.chess.architecture.ports;

import java.sql.SQLException;

public interface Action {
    void execute() throws SQLException;
}
