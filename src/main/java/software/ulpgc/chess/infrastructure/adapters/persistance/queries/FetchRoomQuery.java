package software.ulpgc.chess.infrastructure.adapters.persistance.queries;

import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.model.room.RoomStatus;
import software.ulpgc.chess.architecture.ports.Deserializer;
import software.ulpgc.chess.architecture.ports.Query;
import software.ulpgc.chess.architecture.ports.Store;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class FetchRoomQuery implements Query<Optional<Room>> {
    private final static String sql = "SELECT code, name, status, white_player_id, black_player_id, game_json FROM rooms WHERE code = ?;";
    private final Connection conn;
    private final String id;
    private final Deserializer deserializer;
    private final Store<Player, Integer> playerStore;

    public FetchRoomQuery(Connection conn, String id, Deserializer deserializer, Store<Player, Integer> playerStore) {
        this.conn = conn;
        this.id = id;
        this.deserializer = deserializer;
        this.playerStore = playerStore;
    }

    @Override
    public Optional<Room> execute() throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, id);
        try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) return Optional.empty();
            return Optional.of(mapRow(rs));
        }
    }

    private Room mapRow(ResultSet rs) throws SQLException {
        Player white = findPlayer(rs, "white_player_id");
        Player black = findPlayer(rs, "black_player_id");
        String gameJson = rs.getString("game_json");
        Game game = (gameJson == null || gameJson.isBlank())
                ? null
                : deserializer.deserialize(gameJson, Game.class);

        return new Room(
                rs.getString("name"),
                rs.getString("code"),
                RoomStatus.valueOf(rs.getString("status")),
                white,
                black,
                game
        );
    }

    private Player findPlayer(ResultSet rs, String column) throws SQLException {
        int id = rs.getInt(column);
        if (rs.wasNull()) return null;
        return playerStore.fetch(id).orElse(null);
    }
}
