package software.ulpgc.chess.infrastructure.adapters.storage;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Store;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class SqliteRoomStore implements Store<Room, String> {
    private final SqliteDatabase database;

    public SqliteRoomStore(SqliteDatabase database) {
        this.database = database;
    }

    @Override
    public void save(Room room) {
        String sql = "INSERT INTO rooms (code, name, status, white_player_id, black_player_id, game_json) VALUES (?, ?, ?, ?, ?, ?, ?, ?);";
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.code());
            ps.setString(2, room.name());
            ps.setString(3, room.status().name());
            ps.setInt(4, room.whitePlayer().id());
            ps.setInt(5, room.blackPlayer().id());
            ps.setString(6, "template");
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error guardando sala " + room.code(), e);
        }
    }

    @Override
    public Optional<Room> fetch(String string) {
        return Optional.empty();
    }

    @Override
    public List<Room> fetchAll() {
        return List.of();
    }
}
