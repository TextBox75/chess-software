package software.ulpgc.chess.architecture.ports;

import java.sql.SQLException;

public interface Query<R> {
    R execute() throws SQLException;
}
