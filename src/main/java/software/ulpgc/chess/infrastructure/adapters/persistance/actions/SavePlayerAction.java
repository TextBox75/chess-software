package software.ulpgc.chess.infrastructure.adapters.persistance.actions;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.ports.Action;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SavePlayerAction implements Action {
    private static final String SQL = "INSERT INTO players (id, name) VALUES (?, ?);";
    private final Connection conn;
    private final Player player;

    public SavePlayerAction(Connection conn, Player player) {
        this.conn = conn;
        this.player = player;
    }

    @Override
    public void execute() throws SQLException {
        PreparedStatement ps = conn.prepareStatement(SQL);
        ps.setInt(1, player.id());
        ps.setString(2, player.name());
        ps.executeUpdate();
    }
}
