package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.frontend.architecture.model.*;
import software.ulpgc.chess.frontend.architecture.usecase.CreateRoom.CreateRoomInput;
import software.ulpgc.chess.frontend.architecture.usecase.JoinRoom.JoinRoomInput;
import software.ulpgc.chess.frontend.architecture.usecase.PlayMove.PlayMoveInput;
import software.ulpgc.chess.frontend.architecture.usecase.Resign.ResignInput;
import software.ulpgc.chess.frontend.architecture.usecase.UseCases;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FrontendUseCasesTest {
    private static final Move E4 = new Move(Square.of("e2"), Square.of("e4"));
    private static final Move E5 = new Move(Square.of("e7"), Square.of("e5"));

    private final UseCases useCases = UseCases.with(new InMemoryChessService());
    private Player ana;
    private Player luis;
    private Room room;

    @BeforeEach
    void setUp() {
        ana = useCases.registerPlayer().execute(" Ana ");
        luis = useCases.registerPlayer().execute("Luis");
        Room created = useCases.createRoom().execute(new CreateRoomInput("Prueba", ana));
        room = useCases.joinRoom().execute(new JoinRoomInput(created.code().toLowerCase(), luis));
    }

    @Test
    @DisplayName("Dos jugadores comparten sala, mueven y la partida queda en el histórico")
    void fullGame() {
        room = useCases.playMove().execute(new PlayMoveInput(room, ana, E4));
        room = useCases.playMove().execute(new PlayMoveInput(room, luis, E5));
        room = useCases.resign().execute(new ResignInput(room.code(), luis));
        assertEquals(Optional.of(Side.WHITE), room.game().winner());

        RoomLists lists = useCases.listRooms().execute(ana);
        assertEquals(1, lists.finished().size());
        assertTrue(lists.mine().isEmpty());
        assertEquals(room.game().position(), Replay.of(lists.finished().getFirst().game().moves()).toEnd().position());
    }

    @Test
    @DisplayName("No deja mover fuera de turno")
    void rejectsMoveOutOfTurn() {
        assertThrows(IllegalStateException.class, () -> useCases.playMove().execute(new PlayMoveInput(room, luis, E5)));
        assertTrue(useCases.findRoom().execute(room.code()).game().moves().isEmpty());
    }

    @Test
    @DisplayName("Rechaza nombres vacíos, códigos mal escritos y salas inexistentes")
    void rejectsIncompleteData() {
        assertThrows(IllegalStateException.class, () -> useCases.registerPlayer().execute("  "));
        assertThrows(IllegalStateException.class, () -> useCases.createRoom().execute(new CreateRoomInput("", ana)));
        assertThrows(IllegalStateException.class, () -> useCases.joinRoom().execute(new JoinRoomInput("A1", ana)));
        assertThrows(IllegalStateException.class, () -> useCases.joinRoom().execute(new JoinRoomInput("ZZZZ", ana)));
    }
}
