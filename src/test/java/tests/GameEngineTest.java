package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.GameEngine;
import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.game.GameStatus;
import software.ulpgc.chess.architecture.model.board.Square;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {
    private Game game;
    private GameEngine engine;

    @BeforeEach
    void setUp() {
        game = Game.initial();
        engine = new GameEngine(game);
    }

    @Test
    void should_start_in_playing_status_with_no_moves() {
        assertEquals(GameStatus.ACTIVE, game.status());
        assertTrue(game.moves().isEmpty());
    }

    @Test
    void should_apply_valid_opening_move_and_record_it() {
        Game updated = engine.play(Square.of("e2"), Square.of("e4"));

        assertEquals(1, updated.moves().size());
        assertEquals(GameStatus.ACTIVE, updated.status());
        assertNotEquals(game, updated);
    }

    @Test
    void should_throw_when_moving_from_empty_square() {
        assertThrows(IllegalStateException.class,
                () -> engine.play(Square.of("e4"), Square.of("e5")));
    }

    @Test
    void should_throw_when_moving_opponent_piece_on_first_turn() {
        assertThrows(IllegalStateException.class,
                () -> engine.play(Square.of("e7"), Square.of("e5")));
    }

    @Test
    void should_throw_on_illegal_pawn_move() {
        // Peón intentando avanzar 3 casillas
        assertThrows(IllegalStateException.class,
                () -> engine.play(Square.of("e2"), Square.of("e5")));
        // Peón intentando mover en diagonal sin capturar
        assertThrows(IllegalStateException.class,
                () -> engine.play(Square.of("e2"), Square.of("d3")));
    }

    @Test
    void should_throw_when_moving_through_blocking_piece() {
        // Torre blanca bloqueada por su propio peón
        assertThrows(IllegalStateException.class,
                () -> engine.play(Square.of("a1"), Square.of("a3")));
        // Alfil blanco bloqueado por peones
        assertThrows(IllegalStateException.class,
                () -> engine.play(Square.of("c1"), Square.of("f4")));
    }

    @Test
    void should_allow_knight_to_jump_over_pieces() {
        Game updated = engine.play(Square.of("g1"), Square.of("f3"));
        assertEquals(1, updated.moves().size());
    }

    @Test
    void should_throw_when_capturing_own_piece() {
        assertThrows(IllegalStateException.class,
                () -> engine.play(Square.of("d1"), Square.of("d2")));
    }

    @Test
    void should_detect_fools_mate() {
        Game current = Game.initial();
        current = play(current, "f2", "f3");
        current = play(current, "e7", "e5");
        current = play(current, "g2", "g4");
        current = play(current, "d8", "h4"); // Jaque mate del loco (Fool's Mate)

        assertEquals(GameStatus.CHECKMATE, current.status());
        assertEquals(4, current.moves().size());
    }

    @Test
    void should_detect_scholars_mate_and_throw_on_further_moves() {
        Game current = Game.initial();
        current = play(current, "e2", "e4");
        current = play(current, "e7", "e5");
        current = play(current, "f1", "c4");
        current = play(current, "b8", "c6");
        current = play(current, "d1", "h5");
        current = play(current, "g8", "f6");
        current = play(current, "h5", "f7");

        assertEquals(GameStatus.CHECKMATE, current.status());
        assertEquals(7, current.moves().size());

        // 8.º movimiento tras jaque mate debe lanzar excepción
        final Game finishedGame = current;
        assertThrows(IllegalStateException.class,
                () -> play(finishedGame, "e8", "e7"));
    }

    private Game play(Game current, String from, String to) {
        return new GameEngine(current).play(Square.of(from), Square.of(to));
    }
}
