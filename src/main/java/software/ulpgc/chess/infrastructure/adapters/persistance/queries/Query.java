package software.ulpgc.chess.infrastructure.adapters.persistance.queries;

import java.sql.Connection;
import java.sql.SQLException;

public interface Query<R> {
    R execute(Connection conn) throws SQLException;
}
