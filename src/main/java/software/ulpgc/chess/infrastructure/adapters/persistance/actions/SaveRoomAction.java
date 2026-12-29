package software.ulpgc.chess.infrastructure.adapters.persistance.actions;

import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.architecture.ports.Mapper;
import software.ulpgc.chess.infrastructure.adapters.mapping.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SaveRoomAction implements Action {
    private final static String SQL = """
        INSERT INTO rooms (code, name, status, white_player_id, black_player_id, game)
        VALUES (?, ?, ?, ?, ?, ?)
        ON CONFLICT(code) DO UPDATE SET
            name = excluded.name,
            status = excluded.status,
            white_player_id = excluded.white_player_id,
            black_player_id = excluded.black_player_id,
            game = excluded.game;
        """;

    private final Room room;
    private final GenericSerializer serializer;
    private final Mapper<GameDto, Game> gameToDtoMapper;

    public SaveRoomAction(Room room, GenericSerializer serializer, Mapper<GameDto, Game> gameToDtoMapper) {
        this.room = room;
        this.serializer = serializer;
        this.gameToDtoMapper = gameToDtoMapper;
    }

    @Override
    public void execute(Connection conn) throws SQLException {
        GameDto gameDto = gameToDtoMapper.map(room.game());

        try (PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, room.code());
            ps.setString(2, room.name());
            ps.setString(3, room.status().toString());
            ps.setString(4, room.whitePlayer().id());
            ps.setString(5, room.blackPlayer().isEmpty() ? "" : room.blackPlayer().get().id());
            ps.setString(6, serializer.serialize(gameDto));
            ps.executeUpdate();
        }
    }
}
