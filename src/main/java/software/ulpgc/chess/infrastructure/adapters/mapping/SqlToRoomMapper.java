package software.ulpgc.chess.infrastructure.adapters.mapping;

import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.model.room.RoomStatus;
import software.ulpgc.chess.architecture.ports.GenericDeserializer;
import software.ulpgc.chess.architecture.ports.Mapper;
import software.ulpgc.chess.architecture.ports.Store;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class SqlToRoomMapper implements Mapper<Room, ResultSet> {
    private final GenericDeserializer deserializer;
    private final Store<Player, Integer> playerStore;
    private final Mapper<Game, GameDto> gameMapper;

    public SqlToRoomMapper(GenericDeserializer deserializer, Store<Player, Integer> playerStore, Mapper<Game, GameDto> gameMapper) {
        this.deserializer = deserializer;
        this.playerStore = playerStore;
        this.gameMapper = gameMapper;
    }

    @Override
    public Room map(ResultSet row) {
        try {
            return new Room(
                    row.getString("name"),
                    row.getString("code"),
                    RoomStatus.valueOf(row.getString("status")),
                    findPlayer(row, "white_player_id").get(),
                    findPlayer(row, "black_player_id"),
                    readGame(row)
            );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Room> mapAll(List<ResultSet> rows) {
        return rows.stream().map(this::map).toList();
    }

    private Optional<Player> findPlayer(ResultSet row, String column) throws SQLException {
        int id = row.getInt(column);
        return row.wasNull() ? Optional.empty() : playerStore.fetch(id);
    }

    private Game readGame(ResultSet row) throws SQLException {
        return gameMapper.map(deserializer.deserialize(row.getString("game"), GameDto.class));
    }
}