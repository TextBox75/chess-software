package software.ulpgc.chess.infrastructure.adapters.persistance.actions;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Serializer;
import software.ulpgc.chess.architecture.ports.Action;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

public class SaveRoomAction implements Action {
    private final static String SQL = "INSERT INTO rooms (code, name, status, white_player_id, black_player_id, game_json) VALUES (?, ?, ?, ?, ?, ?);";
    private final Connection conn;
    private final Room room;
    private final Serializer serializer;

    public SaveRoomAction(Connection conn, Room room, Serializer serializer) {
        this.conn = conn;
        this.room = room;
        this.serializer = serializer;
    }

    @Override
    public void execute() throws SQLException {
        PreparedStatement ps = conn.prepareStatement(SQL);
        ps.setString(1, room.code());
        ps.setString(2, room.name());
        ps.setString(3, room.status().name());
        setNullableInt(ps, 4, room.whitePlayer() != null ? room.whitePlayer().id() : null);
        setNullableInt(ps, 5, room.blackPlayer() != null ? room.blackPlayer().id() : null);
        ps.setString(6, serializer.serialize(room.game()));
        ps.executeUpdate();
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) ps.setNull(index, Types.INTEGER);
        else ps.setInt(index, value);
    }
}
