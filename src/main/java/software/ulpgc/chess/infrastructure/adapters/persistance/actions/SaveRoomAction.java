package software.ulpgc.chess.infrastructure.adapters.persistance.actions;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Serializer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

public class SaveRoomAction implements Action {
    private final static String SQL = """
        INSERT INTO rooms (code, name, status, white_player_id, black_player_id, game_json)
        VALUES (?, ?, ?, ?, ?, ?)
        ON CONFLICT(code) DO UPDATE SET
            name = excluded.name,
            status = excluded.status,
            white_player_id = excluded.white_player_id,
            black_player_id = excluded.black_player_id,
            game_json = excluded.game_json;
        """;

    private final Room room;
    private final Serializer serializer;

    public SaveRoomAction(Room room, Serializer serializer) {
        this.room = room;
        this.serializer = serializer;
    }

    @Override
    public void execute(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, room.code());
            ps.setString(2, room.name());
            ps.setString(3, room.status().name());
            setNullableInt(ps, 4, room.whitePlayer() != null ? room.whitePlayer().id() : null);
            setNullableInt(ps, 5, room.blackPlayer() != null ? room.blackPlayer().id() : null);
            ps.setString(6, serializer.serialize(room.game()));
            ps.executeUpdate();
        }
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) ps.setNull(index, Types.INTEGER);
        else ps.setInt(index, value);
    }
}
