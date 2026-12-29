package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.game.GameStatus;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.model.room.RoomStatus;
import software.ulpgc.chess.architecture.ports.*;
import software.ulpgc.chess.architecture.usecase.CreateRoomUseCase;
import software.ulpgc.chess.architecture.usecase.JoinRoomUseCase;
import software.ulpgc.chess.architecture.usecase.PlayUseCase;
import software.ulpgc.chess.architecture.usecase.ResignUseCase;
import software.ulpgc.chess.infrastructure.adapters.mapping.DtoToGameMapper;
import software.ulpgc.chess.infrastructure.adapters.mapping.GameDto;
import software.ulpgc.chess.infrastructure.adapters.mapping.GameToDtoMapper;
import software.ulpgc.chess.infrastructure.adapters.mapping.SqlToRoomMapper;
import software.ulpgc.chess.infrastructure.adapters.persistance.SqliteDatabase;
import software.ulpgc.chess.infrastructure.adapters.persistance.SqlitePlayerStore;
import software.ulpgc.chess.infrastructure.adapters.persistance.SqliteRoomStore;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.CreatePlayerTableAction;
import software.ulpgc.chess.infrastructure.adapters.persistance.actions.CreateRoomTableAction;
import software.ulpgc.chess.infrastructure.adapters.serialization.*;

import java.nio.file.Path;
import java.sql.ResultSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    @TempDir
    Path tempDir;

    private Path dbPath;
    private GenericSerializer serializer;
    private GenericDeserializer deserializer;
    private Mapper<GameDto, Game> gameToDtoMapper;
    private Mapper<Game, GameDto> dtoToGameMapper;

    private Store<Player, String> playerStore;
    private Store<Room, String> roomStore;

    private CreateRoomUseCase createRoomUseCase;
    private JoinRoomUseCase joinRoomUseCase;
    private PlayUseCase playUseCase;
    private ResignUseCase resignUseCase;

    private Player ana;
    private Player luis;
    private Player eva;

    @BeforeEach
    void setUp() {
        dbPath = tempDir.resolve("test-chess.db");
        serializer = new JsonSerializer();
        deserializer = new JsonDeserializer();

        ClassSerializer<Position> fenSerializer = new FenPositionSerializer(
                new FenBoardSerializer(),
                new FenCastlingSerializer()
        );
        ClassDeserializer<Position> fenDeserializer = new FenPositionDeserializer(
                new FenBoardDeserializer(),
                new FenCastlingDeserializer()
        );

        gameToDtoMapper = new GameToDtoMapper(fenSerializer);
        dtoToGameMapper = new DtoToGameMapper(fenDeserializer);

        SqliteDatabase db = newDatabase();
        playerStore = new SqlitePlayerStore(db);
        Mapper<Room, ResultSet> sqlToRoomMapper = new SqlToRoomMapper(deserializer, playerStore, dtoToGameMapper);
        roomStore = new SqliteRoomStore(db, serializer, gameToDtoMapper, sqlToRoomMapper);

        createRoomUseCase = new CreateRoomUseCase(roomStore, playerStore);
        joinRoomUseCase = new JoinRoomUseCase(roomStore, playerStore);
        playUseCase = new PlayUseCase(roomStore, playerStore);
        resignUseCase = new ResignUseCase(roomStore, playerStore);

        ana = new Player("Ana", UUID.randomUUID().toString());
        luis = new Player("Luis", UUID.randomUUID().toString());
        eva = new Player("Eva", UUID.randomUUID().toString());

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

    private Room createRoom(String name, String playerId) {
        return createRoomUseCase.execute(new CreateRoomUseCase.CreateRoomInput(name, playerId));
    }

    private Room joinRoom(String code, String playerId) {
        return joinRoomUseCase.execute(new JoinRoomUseCase.JoinRoomInput(code, playerId));
    }

    private Room play(String code, String playerId, String from, String to) {
        return playUseCase.execute(new PlayUseCase.PlayInput(playerId, code, Square.of(from), Square.of(to)));
    }

    private Room resign(String code, String playerId) {
        return resignUseCase.execute(new ResignUseCase.ResignInput(playerId, code));
    }

    private Store<Room, String> restartedRoomStore() {
        SqliteDatabase restartedDb = newDatabase();
        Store<Player, String> restartedPlayerStore = new SqlitePlayerStore(restartedDb);
        Mapper<Room, ResultSet> restartedSqlToRoomMapper = new SqlToRoomMapper(deserializer, restartedPlayerStore, dtoToGameMapper);
        return new SqliteRoomStore(restartedDb, serializer, gameToDtoMapper, restartedSqlToRoomMapper);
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
            assertNotNull(persisted.game());
            assertEquals(Optional.empty(), persisted.game().winner());
        }

        @Test
        @DisplayName("No se puede crear una sala con un jugador inexistente")
        void shouldRejectCreatingRoomWithUnknownPlayer() {
            assertThrows(RuntimeException.class, () -> createRoom("Sala Fantasma", "unknown-id"));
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
            assertNotNull(persisted.game());
            assertEquals(GameStatus.ACTIVE, persisted.game().status());
            assertEquals(Side.WHITE, persisted.game().position().state().side());
            assertTrue(persisted.game().moves().isEmpty());
            assertTrue(persisted.game().winner().isEmpty());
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
            assertThrows(RuntimeException.class, () -> joinRoom(created.code(), "unknown-id"));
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

            assertThrows(RuntimeException.class, () -> play(code, ana.id(), "e2", "e5"));

            Room persisted = roomStore.fetch(code).orElseThrow();
            assertEquals(Side.WHITE, persisted.game().position().state().side());
            assertTrue(persisted.game().moves().isEmpty());
            assertTrue(persisted.game().winner().isEmpty());
        }

        @Test
        @DisplayName("Jaque Mate del Pastor finaliza la sala, asigna ganador y se conserva tras reiniciar")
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

            // 8.º movimiento tras jaque mate debe rechazarse y no avanzar la partida
            assertThrows(RuntimeException.class, () -> play(code, luis.id(), "e8", "e7"));

            Room reloaded = restartedRoomStore().fetch(code).orElseThrow();
            assertEquals("Sala Mate", reloaded.name());
            assertEquals(RoomStatus.FINISHED, reloaded.status());
            assertEquals(7, reloaded.game().moves().size());
            assertEquals(GameStatus.CHECKMATE, reloaded.game().status());
            assertEquals(Optional.of(Side.WHITE), reloaded.game().winner());
        }
    }

    @Nested
    @DisplayName("Rendición y ganador (SQLite)")
    class ResignTests {

        @Test
        @DisplayName("Si blancas se rinden, gana negras y se persiste tras reiniciar")
        void shouldAssignBlackWinnerWhenWhiteResigns() {
            Room created = createRoom("Sala Rendición Blancas", ana.id());
            String code = created.code();
            joinRoom(code, luis.id());

            play(code, ana.id(), "e2", "e4");
            resign(code, ana.id());

            Room reloaded = restartedRoomStore().fetch(code).orElseThrow();
            assertEquals(RoomStatus.FINISHED, reloaded.status());
            assertEquals(GameStatus.RESIGNED, reloaded.game().status());
            assertEquals(Optional.of(Side.BLACK), reloaded.game().winner());
            assertEquals(1, reloaded.game().moves().size());
        }

        @Test
        @DisplayName("Si negras se rinden, gana blancas y se persiste tras reiniciar")
        void shouldAssignWhiteWinnerWhenBlackResigns() {
            Room created = createRoom("Sala Rendición Negras", ana.id());
            String code = created.code();
            joinRoom(code, luis.id());

            resign(code, luis.id());

            Room reloaded = restartedRoomStore().fetch(code).orElseThrow();
            assertEquals(RoomStatus.FINISHED, reloaded.status());
            assertEquals(GameStatus.RESIGNED, reloaded.game().status());
            assertEquals(Optional.of(Side.WHITE), reloaded.game().winner());
        }

        @Test
        @DisplayName("No se puede rendirse en una sala en WAITING ni si la sala no existe")
        void shouldRejectResignWhileWaitingOrMissingRoom() {
            Room created = createRoom("Sala Espera", ana.id());

            assertThrows(RuntimeException.class, () -> resign(created.code(), ana.id()));
            assertThrows(RuntimeException.class, () -> resign("ZZZZ", ana.id()));
        }

        @Test
        @DisplayName("No puede rendirse un jugador ajeno a la sala ni un jugador inexistente")
        void shouldRejectResignByOutsiderOrUnknownPlayer() {
            Room created = createRoom("Sala Ajena", ana.id());
            String code = created.code();
            joinRoom(code, luis.id());

            assertThrows(RuntimeException.class, () -> resign(code, eva.id()));
            assertThrows(RuntimeException.class, () -> resign(code, "unknown-id"));

            Room persisted = roomStore.fetch(code).orElseThrow();
            assertEquals(RoomStatus.PLAYING, persisted.status());
            assertEquals(GameStatus.ACTIVE, persisted.game().status());
            assertTrue(persisted.game().winner().isEmpty());
        }

        @Test
        @DisplayName("No se puede mover ni volver a rendirse después de una rendición")
        void shouldRejectPlayOrSecondResignAfterResignation() {
            Room created = createRoom("Sala Terminada", ana.id());
            String code = created.code();
            joinRoom(code, luis.id());

            resign(code, ana.id());

            assertThrows(RuntimeException.class, () -> play(code, ana.id(), "e2", "e4"));
            assertThrows(RuntimeException.class, () -> resign(code, luis.id()));
        }
    }
}