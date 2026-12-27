package software.ulpgc.chess.infrastructure.adapters.persistance.queries;

import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.model.room.RoomStatus;
import software.ulpgc.chess.architecture.ports.Deserializer;
import software.ulpgc.chess.architecture.ports.Store;

import java.sql.ResultSet;
import java.sql.SQLException;

public class RoomRowMapper {
    private final Deserializer deserializer;
    private final Store<Player, Integer> playerStore;

    public RoomRowMapper(Deserializer deserializer, Store<Player, Integer> playerStore) {
        this.deserializer = deserializer;
        this.playerStore = playerStore;
    }

    public Room mapRow(ResultSet rs) throws SQLException {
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
