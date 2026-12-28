package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.GameStatus;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.model.room.RoomStatus;
import software.ulpgc.chess.architecture.ports.GenericDeserializer;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.architecture.usecase.CreateRoomUseCase;
import software.ulpgc.chess.architecture.usecase.JoinRoomUseCase;
import software.ulpgc.chess.architecture.usecase.PlayUseCase;
import software.ulpgc.chess.infrastructure.adapters.persistance.SqliteDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistance.SqlitePlayerStore;
import software.ulpgc.chess.infrastructure.adapters.persistance.SqliteRoomStore;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.CreatePlayerTableAction;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.CreateRoomTableAction;
import software.ulpgc.chess.infrastructure.adapters.serialization.JsonDeserializer;
import software.ulpgc.chess.infrastructure.adapters.serialization.JsonSerializer;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    @TempDir
    Path tempDir;

    private Path dbPath;
    private GenericSerializer serializer;
    private GenericDeserializer deserializer;
    private Store<Player, Integer> playerStore;
    private Store<Room, String> roomStore;

    private Player ana;
    private Player luis;
    private Player eva;

    @BeforeEach
    void setUp() {
        dbPath = tempDir.resolve("test-chess.db");
        serializer = new JsonSerializer();
        deserializer = new JsonDeserializer();

        SqliteDatabase db = newDatabase();
        playerStore = new SqlitePlayerStore(db);
        roomStore = new SqliteRoomStore(db, playerStore, serializer, deserializer);

        ana = new Player("Ana", 1);
        luis = new Player("Luis", 2);
        eva = new Player("Eva", 3);

        playerStore.save(ana);
        playerStore.save(luis);
        playerStore.save(eva);
    }

    private SqliteDatabase newDatabase() {
        return new SqliteDatabase(dbPath, List.of(
                new CreatePlayerTableAction(),
                new CreateRoomTableAction()
        ));
    }

    private Room createRoom(String name, Integer playerId) {
        return new CreateRoomUseCase(roomStore, playerStore, name, playerId).execute();
    }

    private Room joinRoom(String code, Integer playerId) {
        return new JoinRoomUseCase(roomStore, playerStore, code, playerId).execute();
    }

    private Room play(String code, Integer playerId, String from, String to) {
        return new PlayUseCase(roomStore, playerStore, playerId, code, Square.of(from), Square.of(to)).execute();
    }

    @Nested
    @DisplayName("Creación de salas (SQLite)")
    class CreateRoomTests {

        @Test
        @DisplayName("Crear una sala la persiste en WAITING con el creador como blancas")
        void shouldCreateRoomInWaitingState() {
            Room room = createRoom("Sala Principal", ana.id());

            Room persisted = roomStore.fetch(room.code()).orElseThrow();
            assertNotNull(persisted.code());
            assertFalse(persisted.code().isBlank());
            assertEquals("Sala Principal", persisted.name());
            assertEquals(RoomStatus.WAITING, persisted.status());
            assertEquals(ana, persisted.whitePlayer());
            assertTrue(persisted.blackPlayer().isEmpty());
            assertTrue(persisted.game().isEmpty());
        }

        @Test
        @DisplayName("No se puede crear una sala con un jugador inexistente")
        void shouldRejectCreatingRoomWithUnknownPlayer() {
            assertThrows(RuntimeException.class, () -> createRoom("Sala Fantasma", 999));
        }

        @Test
        @DisplayName("Dos salas creadas consecutivamente tienen códigos distintos")
        void shouldGenerateUniqueRoomCodes() {
            Room r1 = createRoom("Sala 1", ana.id());
            Room r2 = createRoom("Sala 2", luis.id());

            assertNotEquals(r1.code(), r2.code());
        }
    }

    @Nested
    @DisplayName("Unión a salas (SQLite)")
    class JoinRoomTests {

        @Test
        @DisplayName("Al unirse un segundo jugador la sala pasa a PLAYING e inicializa la partida")
        void shouldJoinRoomAndStartGame() {
            Room created = createRoom("Sala Partida", ana.id());
            joinRoom(created.code(), luis.id());

            Room persisted = roomStore.fetch(created.code()).orElseThrow();
            assertEquals(RoomStatus.PLAYING, persisted.status());
            assertEquals(ana, persisted.whitePlayer());
            assertTrue(persisted.blackPlayer().isPresent());
            assertEquals(luis, persisted.blackPlayer().orElseThrow());
            assertTrue(persisted.game().isPresent());
            assertEquals(GameStatus.PLAYING, persisted.game().orElseThrow().status());
            assertEquals(Side.WHITE, persisted.game().orElseThrow().position().state().side());
            assertTrue(persisted.game().orElseThrow().moves().isEmpty());
        }

        @Test
        @DisplayName("No se puede unir a una sala inexistente")
        void shouldRejectJoiningNonExistentRoom() {
            assertThrows(RuntimeException.class, () -> joinRoom("ZZZZ", luis.id()));
        }

        @Test
        @DisplayName("No se puede unir un jugador inexistente a una sala válida")
        void shouldRejectUnknownPlayerJoiningRoom() {
            Room created = createRoom("Sala Test", ana.id());
            assertThrows(RuntimeException.class, () -> joinRoom(created.code(), 999));
        }

        @Test
        @DisplayName("El mismo jugador no puede unirse dos veces a su propia sala")
        void shouldRejectSamePlayerJoiningTwice() {
            Room created = createRoom("Sala Duplicada", ana.id());
            assertThrows(RuntimeException.class, () -> joinRoom(created.code(), ana.id()));
        }

        @Test
        @DisplayName("Un tercer jugador no puede unirse a una sala llena")
        void shouldRejectThirdPlayerInFullRoom() {
            Room created = createRoom("Sala Llena", ana.id());
            joinRoom(created.code(), luis.id());

            assertThrows(RuntimeException.class, () -> joinRoom(created.code(), eva.id()));
        }
    }

    @Nested
    @DisplayName("Jugadas, errores y persistencia entre reinicios (SQLite)")
    class PlayAndPersistenceTests {

        @Test
        @DisplayName("No se permite mover antes de que entre el segundo jugador")
        void shouldRejectMoveWhileWaiting() {
            Room created = createRoom("Sala Esperando", ana.id());
            assertThrows(RuntimeException.class, () -> play(created.code(), ana.id(), "e2", "e4"));
        }

        @Test
        @DisplayName("No se permite mover en el turno del rival ni a un jugador ajeno a la sala")
        void shouldRejectWrongTurnAndOutsider() {
            Room created = createRoom("Sala Turnos", ana.id());
            String code = created.code();
            joinRoom(code, luis.id());

            assertThrows(RuntimeException.class, () -> play(code, luis.id(), "e7", "e5"));
            assertThrows(RuntimeException.class, () -> play(code, eva.id(), "e2", "e4"));
        }

        @Test
        @DisplayName("Un movimiento ilegal no altera el turno ni el historial guardado en SQLite")
        void shouldKeepRoomStateUnchangedOnIllegalMove() {
            Room created = createRoom("Sala Ilegal", ana.id());
            String code = created.code();
            joinRoom(code, luis.id());

            try {
                play(code, ana.id(), "e2", "e5");
            } catch (RuntimeException ignored) {
            }

            Room persisted = roomStore.fetch(code).orElseThrow();
            var game = persisted.game().orElseThrow();
            assertEquals(Side.WHITE, game.position().state().side());
            assertTrue(game.moves().isEmpty());
        }

        @Test
        @DisplayName("Jaque Mate del Pastor se persiste en SQLite y se conserva tras reiniciar los stores")
        void shouldPersistScholarsMateAcrossRestarts() {
            Room created = createRoom("Sala Mate", ana.id());
            String code = created.code();
            joinRoom(code, luis.id());

            play(code, ana.id(), "e2", "e4");
            play(code, luis.id(), "e7", "e5");
            play(code, ana.id(), "f1", "c4");
            play(code, luis.id(), "b8", "c6");
            play(code, ana.id(), "d1", "h5");
            play(code, luis.id(), "g8", "f6");
            play(code, ana.id(), "h5", "f7");

            // 8.º movimiento tras jaque mate no debe avanzar la partida
            try {
                play(code, luis.id(), "e8", "e7");
            } catch (RuntimeException ignored) {
            }

            // Simulamos reinicio del backend abriendo una nueva instancia sobre el mismo fichero .db
            SqliteDatabase restartedDb = newDatabase();
            Store<Player, Integer> restartedPlayerStore = new SqlitePlayerStore(restartedDb);
            Store<Room, String> restartedRoomStore = new SqliteRoomStore(restartedDb, restartedPlayerStore, serializer, deserializer);

            Room reloaded = restartedRoomStore.fetch(code).orElseThrow();
            var game = reloaded.game().orElseThrow();
            assertEquals("Sala Mate", reloaded.name());
            assertEquals(7, game.moves().size());
            assertEquals(GameStatus.CHECKMATE, game.status());
        }
    }
}
