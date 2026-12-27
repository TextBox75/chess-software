package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.GameEngine;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.CastlingRight;
import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.game.GameStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GameRulesEdgeCasesTest {

    private Game game;

    @BeforeEach
    void setUp() {
        game = Game.initial();
    }

    private Game playSequence(Game start, String... squares) {
        Game current = start;
        for (int i = 0; i < squares.length; i += 2) {
            Square from = Square.of(squares[i]);
            Square to = Square.of(squares[i + 1]);
            Game next = new GameEngine(current).play(from, to);
            assertNotSame(current, next,
                    "El movimiento legal " + squares[i] + " -> " + squares[i + 1] + " no debería devolver 'this'");
            current = next;
        }
        return current;
    }

    private void assertIllegal(Game current, String from, String to) {
        Game result = new GameEngine(current).play(Square.of(from), Square.of(to));
        assertSame(current, result,
                "El movimiento " + from + " -> " + to + " debería ser ilegal y devolver 'this'");
        assertEquals(current.position().state().side(), result.position().state().side(),
                "El turno no debe cambiar tras un movimiento ilegal");
        assertEquals(current.moves().size(), result.moves().size(),
                "El historial no debe crecer tras un movimiento ilegal");
    }

    @Nested
    @DisplayName("Jaque, bloqueo y clavadas (Pins)")
    class CheckAndPinTests {

        @Test
        @DisplayName("Estando en jaque, no se puede hacer un movimiento que no lo resuelva")
        void cannotIgnoreCheck() {
            Game inCheck = playSequence(game,
                    "e2", "e4",
                    "f7", "f6",
                    "d1", "h5" // jaque al rey negro en e8
            );

            assertIllegal(inCheck, "a7", "a6"); // ignora el jaque
            assertIllegal(inCheck, "b8", "c6"); // no bloquea ni captura

            // Bloquear con g7 -> g6 sí es legal y resuelve el jaque
            Game resolved = playSequence(inCheck, "g7", "g6");
            assertEquals(GameStatus.PLAYING, resolved.status());
            assertEquals(Side.WHITE, resolved.position().state().side());
        }

        @Test
        @DisplayName("No se puede mover una pieza clavada si deja al propio rey en jaque")
        void cannotMovePinnedPiece() {
            Game pinned = playSequence(game,
                    "e2", "e4",
                    "f7", "f6",
                    "d1", "h5", // jaque
                    "g7", "g6", // bloquea, pero el peón g6 queda clavado por la dama en h5
                    "a2", "a3"  // jugada de espera de blancas
            );

            assertIllegal(pinned, "g6", "g5"); // descubriría el jaque de la dama h5 al rey e8
        }

        @Test
        @DisplayName("El rey no puede moverse a una casilla que sigue atacada")
        void kingCannotMoveIntoCheck() {
            Game inCheck = playSequence(game,
                    "e2", "e4",
                    "f7", "f6",
                    "d1", "h5" // dama en h5 controla h5-g6-f7-e8
            );

            assertIllegal(inCheck, "e8", "f7"); // sigue en la diagonal de la dama
        }
    }

    @Nested
    @DisplayName("Casos límite de enroque")
    class CastlingEdgeCasesTests {

        @Test
        @DisplayName("No se puede enrocar estando en jaque")
        void cannotCastleOutOfCheck() {
            Game inCheck = playSequence(game,
                    "e2", "e4", "d7", "d5",
                    "e4", "d5", "e7", "e6",
                    "g1", "f3", "e6", "d5",
                    "f1", "c4", "d8", "e7" // jaque al rey blanco por la columna e abierta
            );

            assertIllegal(inCheck, "e1", "g1");
        }

        @Test
        @DisplayName("Mover una torre revoca solo el derecho de enroque de ese flanco")
        void movingRookRevokesOnlyThatSideCastling() {
            Game g = playSequence(game,
                    "e2", "e4", "e7", "e5",
                    "g1", "f3", "b8", "c6",
                    "f1", "c4", "g8", "f6",
                    "h1", "f1", "a7", "a6",
                    "f1", "h1", "h7", "h6"
            );

            assertFalse(g.position().state().castlingRights().contains(CastlingRight.WHITE_KING_SIDE));
            assertTrue(g.position().state().castlingRights().contains(CastlingRight.WHITE_QUEEN_SIDE));
            assertIllegal(g, "e1", "g1");
        }
    }

    @Nested
    @DisplayName("Peón negro (dirección opuesta)")
    class BlackPawnTests {

        @Test
        @DisplayName("Peón negro avanza 2 casillas desde fila 7 y captura en diagonal hacia abajo")
        void blackPawnDoubleAdvanceAndCapture() {
            Game afterDouble = playSequence(game,
                    "a2", "a3",
                    "e7", "e5"
            );
            assertEquals(Optional.of(Square.of("e6")), afterDouble.position().state().enPassantTarget());

            Game afterCapture = playSequence(afterDouble,
                    "d2", "d4",
                    "e5", "d4"
            );
            assertTrue(afterCapture.position().board().pieceAt(Square.of("e5")).isEmpty());
            assertTrue(afterCapture.position().board().pieceAt(Square.of("d4")).isPresent());
            assertEquals(Side.BLACK, afterCapture.position().board().pieceAt(Square.of("d4")).get().side());
        }
    }
}
