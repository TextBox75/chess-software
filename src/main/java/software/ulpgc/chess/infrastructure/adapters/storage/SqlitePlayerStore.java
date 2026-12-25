package software.ulpgc.chess.infrastructure.adapters.storage;

import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.ports.Store;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlitePlayerStore implements Store<Player, Integer> {
    private final SqliteDatabase database;

    public SqlitePlayerStore(SqliteDatabase database) {
        this.database = database;
    }

    @Override
    public void save(Player player) {
        String sql = "INSERT INTO players (id, name) VALUES (?, ?);";
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, player.id());
            ps.setString(2, player.name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error guardando jugador " + player.id(), e);
        }
    }

    @Override
    public Optional<Player> fetch(Integer id) {
        String sql = "SELECT * FROM players WHERE id = ?;";
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new Player(rs.getString("name"), rs.getInt("id")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Player> fetchAll() {
        String sql = "SELECT id, name FROM players;";
        List<Player> players = new ArrayList<>();
        try (Connection conn = database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                players.add(new Player(rs.getString("name"), rs.getInt("id")));
            }
            return players;
        } catch (SQLException e) {
            throw new RuntimeException("Error listando jugadores", e);
        }
    }
}
