package software.ulpgc.chess.infrastructure.adapters.persistance.actions;

import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.infrastructure.adapters.mapping.GameDto;
import software.ulpgc.chess.infrastructure.adapters.mapping.GameToDtoMapper;
import software.ulpgc.chess.infrastructure.adapters.mapping.RoomDto;
import software.ulpgc.chess.infrastructure.adapters.mapping.RoomToDtoMapper;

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
    private final RoomToDtoMapper roomToDtoMapper;
    private final GameToDtoMapper gameToDtoMapper;

    public SaveRoomAction(Room room, GenericSerializer serializer, RoomToDtoMapper roomToDtoMapper, GameToDtoMapper gameToDtoMapper) {
        this.room = room;
        this.serializer = serializer;
        this.roomToDtoMapper = roomToDtoMapper;
        this.gameToDtoMapper = gameToDtoMapper;
    }

    @Override
    public void execute(Connection conn) throws SQLException {
        RoomDto roomDto = roomToDtoMapper.map(this.room);
        GameDto gameDto = gameToDtoMapper.map(room.game().get());

        try (PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, roomDto.code());
            ps.setString(2, roomDto.name());
            ps.setString(3, roomDto.status());
            ps.setInt(4, roomDto.whitePlayer());
            ps.setInt(5, roomDto.blackPlayer());
            ps.setString(6, serializer.serialize(gameDto));
            ps.executeUpdate();
        }
    }
}
