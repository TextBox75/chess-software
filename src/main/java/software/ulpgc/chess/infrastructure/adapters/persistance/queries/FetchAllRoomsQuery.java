package software.ulpgc.chess.infrastructure.adapters.persistance.queries;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Mapper;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FetchAllRoomsQuery implements Query<List<Room>> {
    private final static String SQL = "SELECT code, name, status, white_player_id, black_player_id, game FROM rooms";
    private final Mapper<Room, ResultSet> rowMapper;

    public FetchAllRoomsQuery(Mapper<Room, ResultSet> rowMapper) {
        this.rowMapper = rowMapper;
    }

    @Override
    public List<Room> execute(Connection conn) throws SQLException {
        List<Room> rooms = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL)) {
            while (rs.next()) {
                rooms.add(rowMapper.map(rs));
            }
        }
        return rooms;
    }
}
