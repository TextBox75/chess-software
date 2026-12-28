package software.ulpgc.chess.infrastructure.adapters.persistance.queries;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Mapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class FetchRoomQuery implements Query<Optional<Room>> {
    private final static String SQL = "SELECT code, name, status, white_player_id, black_player_id, game FROM rooms WHERE code = ?;";
    private final String id;
    private final Mapper<Room, ResultSet> rowMapper;

    public FetchRoomQuery(String id, Mapper<Room, ResultSet> rowMapper) {
        this.id = id;
        this.rowMapper = rowMapper;
    }

    @Override
    public Optional<Room> execute(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(rowMapper.map(rs));
            }
        }
    }
}
