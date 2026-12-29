package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.GameEngine;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GameMovementTest {

    private Game game;
    private GameEngine engine;

    @BeforeEach
    void setUp() {
        game = Game.initial();
        engine = new GameEngine(game);
    }

    /**
     * Ejecuta una secuencia de movimientos en pares (from, to) comprobando que todos son legales.
     */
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
        assertThrows(IllegalStateException.class,
                () -> new GameEngine(current).play(Square.of(from), Square.of(to)),
                "El movimiento " + from + " -> " + to + " debería lanzar excepción por ser ilegal");
    }

    @Nested
    @DisplayName("Reglas generales, turnos e inmutabilidad")
    class GeneralRulesTests {

        @Test
        @DisplayName("Estado inicial: turno de blancas, historial vacío y todos los enroques disponibles")
        void initialGameState() {
            assertEquals(Side.WHITE, game.position().state().side());
            assertEquals(GameStatus.ACTIVE, game.status());
            assertTrue(game.moves().isEmpty());
            assertTrue(game.position().state().enPassantTarget().isEmpty());
            assertEquals(CastlingRight.all(), game.position().state().castlingRights());
        }

        @Test
        @DisplayName("Inmutabilidad: jugar un movimiento legal no altera el objeto Game original")
        void gameIsImmutableAfterMove() {
            Game next = engine.play(Square.of("a2"), Square.of("a3"));

            assertNotSame(game, next);
            assertEquals(Side.WHITE, game.position().state().side());
            assertTrue(game.moves().isEmpty());
            assertTrue(game.position().board().pieceAt(Square.of("a2")).isPresent());
            assertTrue(game.position().board().pieceAt(Square.of("a3")).isEmpty());

            assertEquals(Side.BLACK, next.position().state().side());
            assertEquals(1, next.moves().size());
            assertTrue(next.position().board().pieceAt(Square.of("a2")).isEmpty());
            assertTrue(next.position().board().pieceAt(Square.of("a3")).isPresent());
        }

        @Test
        @DisplayName("No se permite mover a la misma casilla (DifferentSquareRule)")
        void cannotMoveToSameSquare() {
            assertIllegal(game, "a2", "a2");
            assertIllegal(game, "g1", "g1");
        }

        @Test
        @DisplayName("No se permite mover desde una casilla vacía (MovingPieceExistsRule)")
        void cannotMoveFromEmptySquare() {
            assertIllegal(game, "e4", "e5");
            assertIllegal(game, "d3", "d4");
        }

        @Test
        @DisplayName("No se permite mover una pieza del rival en tu turno")
        void cannotMoveOpponentPiece() {
            assertIllegal(game, "a7", "a6");
            Game afterWhite = playSequence(game, "e2", "e4");
            assertIllegal(afterWhite, "d2", "d4"); // ahora es turno de negras
        }

        @Test
        @DisplayName("No se permite capturar una pieza del mismo color (OpponentCaptureRule)")
        void cannotCaptureOwnPiece() {
            assertIllegal(game, "a1", "a2");
            assertIllegal(game, "d1", "d2");
            assertIllegal(game, "e1", "e2");
            assertIllegal(game, "g1", "e2");
        }

        @Test
        @DisplayName("El turno alterna correctamente durante varios movimientos seguidos")
        void turnAlternatesProperly() {
            Game g = game;
            assertEquals(Side.WHITE, g.position().state().side());
            g = playSequence(g, "e2", "e4");
            assertEquals(Side.BLACK, g.position().state().side());
            g = playSequence(g, "e7", "e5");
            assertEquals(Side.WHITE, g.position().state().side());
            g = playSequence(g, "g1", "f3");
            assertEquals(Side.BLACK, g.position().state().side());
            g = playSequence(g, "b8", "c6");
            assertEquals(Side.WHITE, g.position().state().side());
            assertEquals(4, g.moves().size());
        }
    }

    @Nested
    @DisplayName("Movimientos de peón y captura al paso (En Passant)")
    class PawnTests {

        @Test
        @DisplayName("Peón blanco avanza 1 casilla (a2 -> a3) y 2 casillas (e2 -> e4)")
        void pawnSingleAndDoubleAdvance() {
            Game g1 = playSequence(game, "a2", "a3");
            assertEquals(Side.BLACK, g1.position().state().side());
            assertTrue(g1.position().state().enPassantTarget().isEmpty());

            Game g2 = playSequence(game, "e2", "e4");
            assertEquals(Side.BLACK, g2.position().state().side());
            assertEquals(Optional.of(Square.of("e3")), g2.position().state().enPassantTarget());
        }

        @Test
        @DisplayName("Peón no puede avanzar 3 casillas ni 2 casillas fuera de su fila inicial")
        void pawnInvalidAdvanceDistances() {
            assertIllegal(game, "a2", "a5");

            Game afterFirst = playSequence(game, "a2", "a3", "a7", "a6");
            assertIllegal(afterFirst, "a3", "a5");
        }

        @Test
        @DisplayName("Peón no puede retroceder ni moverse en horizontal ni en diagonal sin captura")
        void pawnInvalidDirections() {
            Game g = playSequence(game, "e2", "e4", "a7", "a6");
            assertIllegal(g, "e4", "e3"); // retroceder
            assertIllegal(g, "e4", "f4"); // horizontal
            assertIllegal(g, "e4", "d5"); // diagonal sin rival
            assertIllegal(g, "e4", "f5"); // diagonal sin rival
        }

        @Test
        @DisplayName("Peón no puede avanzar sobre una casilla ocupada ni saltar una pieza en doble avance")
        void pawnBlockedAdvance() {
            Game g = playSequence(game, "e2", "e4", "e7", "e5");
            assertIllegal(g, "e4", "e5"); // casilla ocupada por peón rival

            Game blockedDouble = playSequence(game, "g1", "f3", "f7", "f6", "f3", "e5");
            // Si hay una pieza en e3, e2 -> e4 también queda bloqueado
            Game knightOnE3 = playSequence(game, "b1", "c3", "a7", "a6", "c3", "e4", "a6", "a5");
            assertIllegal(knightOnE3, "e2", "e4");
            assertIllegal(blockedDouble, "e2", "e4");
        }

        @Test
        @DisplayName("Peón captura en diagonal a una pieza rival (e4 x d5)")
        void pawnDiagonalCapture() {
            Game g = playSequence(game, "e2", "e4", "d7", "d5");
            Game afterCapture = playSequence(g, "e4", "d5");

            assertTrue(afterCapture.position().board().pieceAt(Square.of("e4")).isEmpty());
            assertTrue(afterCapture.position().board().pieceAt(Square.of("d5")).isPresent());
            assertEquals(Side.WHITE, afterCapture.position().board().pieceAt(Square.of("d5")).get().side());
            assertEquals(Side.BLACK, afterCapture.position().state().side());
        }

        @Test
        @DisplayName("Captura al paso (En Passant) legal elimina el peón rival adyacente")
        void enPassantCaptureIsLegal() {
            Game g = playSequence(game,
                    "e2", "e4",
                    "a7", "a6",
                    "e4", "e5",
                    "d7", "d5"
            );
            assertEquals(Optional.of(Square.of("d6")), g.position().state().enPassantTarget());

            Game afterEnPassant = playSequence(g, "e5", "d6");
            assertTrue(afterEnPassant.position().board().pieceAt(Square.of("e5")).isEmpty());
            assertTrue(afterEnPassant.position().board().pieceAt(Square.of("d6")).isPresent());
            assertTrue(afterEnPassant.position().board().pieceAt(Square.of("d5")).isEmpty(),
                    "El peón negro en d5 debe haber sido capturado al paso");
            assertTrue(afterEnPassant.position().state().enPassantTarget().isEmpty());
        }

        @Test
        @DisplayName("No se puede capturar al paso un turno después (el objetivo expira)")
        void enPassantExpiresAfterOneTurn() {
            Game g = playSequence(game,
                    "e2", "e4",
                    "a7", "a6",
                    "e4", "e5",
                    "d7", "d5",
                    "a2", "a3",
                    "h7", "h6"
            );
            assertTrue(g.position().state().enPassantTarget().isEmpty());
            assertIllegal(g, "e5", "d6");
        }

        @Test
        @DisplayName("Captura al paso (En Passant) legal con peón negro elimina el peón blanco adyacente")
        void blackEnPassantCaptureIsLegal() {
            Game g = playSequence(game,
                    "a2", "a3",
                    "d7", "d5",
                    "a3", "a4",
                    "d5", "d4",
                    "e2", "e4"
            );
            assertEquals(Optional.of(Square.of("e3")), g.position().state().enPassantTarget());

            Game afterEnPassant = playSequence(g, "d4", "e3");
            assertTrue(afterEnPassant.position().board().pieceAt(Square.of("d4")).isEmpty());
            assertTrue(afterEnPassant.position().board().pieceAt(Square.of("e3")).isPresent());
            assertEquals(Side.BLACK, afterEnPassant.position().board().pieceAt(Square.of("e3")).get().side());
            assertTrue(afterEnPassant.position().board().pieceAt(Square.of("e4")).isEmpty(),
                    "El peón blanco en e4 debe haber sido capturado al paso");
            assertTrue(afterEnPassant.position().state().enPassantTarget().isEmpty());
        }

        @Test
        @DisplayName("No se permite capturar al paso si descubre un jaque horizontal al propio rey")
        void cannotEnPassantWhenPinnedHorizontally() {
            Position pinnedPosition = new Position(
                    new Board(Map.of(
                            Square.of("a5"), Piece.WhiteKing,
                            Square.of("e5"), Piece.WhitePawn,
                            Square.of("d5"), Piece.BlackPawn,
                            Square.of("h5"), Piece.BlackRook,
                            Square.of("e8"), Piece.BlackKing
                    )),
                    new State(Side.WHITE, Set.of(), Optional.of(Square.of("d6")))
            );
            Game pinnedGame = new Game(pinnedPosition, GameStatus.ACTIVE, List.of(), Optional.empty());

            assertIllegal(pinnedGame, "e5", "d6");
        }
    }

    @Nested
    @DisplayName("Movimientos de Caballo, Alfil, Torre, Dama y Rey")
    class PieceGeometryTests {

        @Test
        @DisplayName("Caballo salta en L sobre otras piezas y rechaza movimientos rectos o diagonales")
        void knightMovements() {
            Game g = playSequence(game, "g1", "f3", "b8", "c6");
            assertTrue(g.position().board().pieceAt(Square.of("f3")).isPresent());
            assertTrue(g.position().board().pieceAt(Square.of("c6")).isPresent());

            assertIllegal(g, "f3", "f5"); // recto
            assertIllegal(g, "f3", "e4"); // diagonal
            assertIllegal(g, "f3", "f4"); // 1 casilla
        }

        @Test
        @DisplayName("Alfil se mueve en diagonal, queda bloqueado por piezas y rechaza líneas rectas")
        void bishopMovements() {
            assertIllegal(game, "f1", "c4"); // bloqueado por peón en e2

            Game g = playSequence(game, "e2", "e4", "e7", "e5");
            g = playSequence(g, "f1", "c4"); // diagonal despejada
            assertEquals(Side.BLACK, g.position().state().side());

            g = playSequence(g, "a7", "a6");
            assertIllegal(g, "c4", "c5"); // vertical ilegal
            assertIllegal(g, "c4", "e4"); // horizontal ilegal
        }

        @Test
        @DisplayName("Torre no salta piezas y se mueve en vertical/horizontal cuando el camino está despejado")
        void rookMovements() {
            assertIllegal(game, "a1", "a3"); // bloqueada por peón en a2

            Game g = playSequence(game, "a2", "a4", "h7", "h6");
            g = playSequence(g, "a1", "a3"); // vertical despejada
            g = playSequence(g, "a7", "a6");
            assertIllegal(g, "a3", "b4"); // diagonal ilegal
            g = playSequence(g, "a3", "d3"); // horizontal despejada
            assertTrue(g.position().board().pieceAt(Square.of("d3")).isPresent());
        }

        @Test
        @DisplayName("Dama se mueve en diagonal, vertical y horizontal, pero no en L ni saltando")
        void queenMovements() {
            assertIllegal(game, "d1", "d3"); // bloqueada por peón en d2

            Game g = playSequence(game, "e2", "e4", "a7", "a6");
            assertIllegal(g, "d1", "e3"); // movimiento de caballo en L
            g = playSequence(g, "d1", "h5"); // diagonal legal
            assertTrue(g.position().board().pieceAt(Square.of("h5")).isPresent());
        }

        @Test
        @DisplayName("Rey avanza 1 casilla en cualquier dirección y no 2 casillas fuera del enroque")
        void kingMovements() {
            Game g = playSequence(game, "e2", "e4", "e7", "e5");
            g = playSequence(g, "e1", "e2"); // 1 casilla vertical
            g = playSequence(g, "a7", "a6");
            assertIllegal(g, "e2", "e4"); // 2 casillas sin enroque
            assertIllegal(g, "e2", "c2"); // 2 casillas horizontales tras moverse
            g = playSequence(g, "e2", "f3"); // 1 casilla diagonal
            assertTrue(g.position().board().pieceAt(Square.of("f3")).isPresent());
        }
    }

    @Nested
    @DisplayName("Enroque y revocación de derechos")
    class CastlingTests {

        @Test
        @DisplayName("Enroque corto blanco (e1 -> g1) mueve rey y torre y revoca derechos blancos")
        void whiteKingSideCastling() {
            Game g = playSequence(game,
                    "e2", "e4", "e7", "e5",
                    "g1", "f3", "b8", "c6",
                    "f1", "c4", "g8", "f6"
            );

            assertTrue(g.position().state().castlingRights().contains(CastlingRight.WHITE_KING_SIDE));
            Game castled = playSequence(g, "e1", "g1");

            assertTrue(castled.position().board().pieceAt(Square.of("g1")).isPresent());
            assertTrue(castled.position().board().pieceAt(Square.of("f1")).isPresent());
            assertTrue(castled.position().board().pieceAt(Square.of("e1")).isEmpty());
            assertTrue(castled.position().board().pieceAt(Square.of("h1")).isEmpty());
            assertFalse(castled.position().state().castlingRights().contains(CastlingRight.WHITE_KING_SIDE));
            assertFalse(castled.position().state().castlingRights().contains(CastlingRight.WHITE_QUEEN_SIDE));
            assertTrue(castled.position().state().castlingRights().contains(CastlingRight.BLACK_KING_SIDE));
        }

        @Test
        @DisplayName("No se puede enrocar si el camino entre el rey y la torre está ocupado")
        void cannotCastleWhenPathBlocked() {
            Game g = playSequence(game,
                    "e2", "e4", "e7", "e5",
                    "f1", "c4", "b8", "c6"
                    // falta sacar el caballo de g1
            );
            assertIllegal(g, "e1", "g1");
        }

        @Test
        @DisplayName("Mover el rey revoca definitivamente los derechos de enroque de ese bando")
        void movingKingRevokesCastlingRights() {
            Game g = playSequence(game,
                    "e2", "e4", "e7", "e5",
                    "g1", "f3", "b8", "c6",
                    "f1", "c4", "g8", "f6",
                    "e1", "e2", "a7", "a6",
                    "e2", "e1", "h7", "h6"
            );

            assertFalse(g.position().state().castlingRights().contains(CastlingRight.WHITE_KING_SIDE));
            assertFalse(g.position().state().castlingRights().contains(CastlingRight.WHITE_QUEEN_SIDE));
            assertIllegal(g, "e1", "g1");
        }
    }

    @Nested
    @DisplayName("Promoción de peón")
    class PromotionTests {

        private Game playPromotion(Game current, String from, String to, Piece promotion) {
            Move move = new Move(Square.of(from), Square.of(to), Optional.of(promotion));
            return new GameEngine(current).play(move);
        }

        private void assertIllegalPromotion(Game current, String from, String to, Piece promotion) {
            Move move = new Move(Square.of(from), Square.of(to), Optional.of(promotion));
            assertThrows(IllegalStateException.class,
                    () -> new GameEngine(current).play(move),
                    "La promoción " + from + " -> " + to + " a " + promotion + " debería lanzar excepción");
        }

        @Test
        @DisplayName("Peón blanco promociona a Dama al llegar a la fila 8")
        void whitePawnPromotesToQueen() {
            Position position = new Position(
                    new Board(Map.of(
                            Square.of("e1"), Piece.WhiteKing,
                            Square.of("e7"), Piece.WhitePawn,
                            Square.of("h8"), Piece.BlackKing
                    )),
                    new State(Side.WHITE, Set.of(), Optional.empty())
            );
            Game promotionGame = new Game(position, GameStatus.ACTIVE, List.of(), Optional.empty());

            Game after = playPromotion(promotionGame, "e7", "e8", Piece.WhiteQueen);

            assertTrue(after.position().board().pieceAt(Square.of("e7")).isEmpty());
            assertEquals(Optional.of(Piece.WhiteQueen), after.position().board().pieceAt(Square.of("e8")));
            assertEquals(Side.BLACK, after.position().state().side());
        }

        @Test
        @DisplayName("Peón negro promociona a Caballo (subpromoción) al llegar a la fila 1")
        void blackPawnPromotesToKnight() {
            Position position = new Position(
                    new Board(Map.of(
                            Square.of("e1"), Piece.WhiteKing,
                            Square.of("a2"), Piece.BlackPawn,
                            Square.of("h8"), Piece.BlackKing
                    )),
                    new State(Side.BLACK, Set.of(), Optional.empty())
            );
            Game promotionGame = new Game(position, GameStatus.ACTIVE, List.of(), Optional.empty());

            Game after = playPromotion(promotionGame, "a2", "a1", Piece.BlackKnight);

            assertTrue(after.position().board().pieceAt(Square.of("a2")).isEmpty());
            assertEquals(Optional.of(Piece.BlackKnight), after.position().board().pieceAt(Square.of("a1")));
            assertEquals(Side.WHITE, after.position().state().side());
        }

        @Test
        @DisplayName("Peón blanco promociona capturando en diagonal")
        void pawnPromotesWhileCapturing() {
            Position position = new Position(
                    new Board(Map.of(
                            Square.of("e1"), Piece.WhiteKing,
                            Square.of("e7"), Piece.WhitePawn,
                            Square.of("d8"), Piece.BlackRook,
                            Square.of("h8"), Piece.BlackKing
                    )),
                    new State(Side.WHITE, Set.of(), Optional.empty())
            );
            Game promotionGame = new Game(position, GameStatus.ACTIVE, List.of(), Optional.empty());

            Game after = playPromotion(promotionGame, "e7", "d8", Piece.WhiteRook);

            assertTrue(after.position().board().pieceAt(Square.of("e7")).isEmpty());
            assertEquals(Optional.of(Piece.WhiteRook), after.position().board().pieceAt(Square.of("d8")));
        }

        @Test
        @DisplayName("No se permite llegar a la última fila sin especificar pieza de promoción")
        void cannotReachLastRankWithoutPromotionPiece() {
            Position position = new Position(
                    new Board(Map.of(
                            Square.of("e1"), Piece.WhiteKing,
                            Square.of("e7"), Piece.WhitePawn,
                            Square.of("h8"), Piece.BlackKing
                    )),
                    new State(Side.WHITE, Set.of(), Optional.empty())
            );
            Game promotionGame = new Game(position, GameStatus.ACTIVE, List.of(), Optional.empty());

            Move moveWithoutPromotion = new Move(Square.of("e7"), Square.of("e8"), Optional.empty());
            assertThrows(IllegalStateException.class,
                    () -> new GameEngine(promotionGame).play(moveWithoutPromotion),
                    "Llegar a la última fila con Optional.empty() debería lanzar excepción");
        }

        @Test
        @DisplayName("No se permite promocionar a Rey ni a Peón")
        void cannotPromoteToKingOrPawn() {
            Position position = new Position(
                    new Board(Map.of(
                            Square.of("e1"), Piece.WhiteKing,
                            Square.of("e7"), Piece.WhitePawn,
                            Square.of("h8"), Piece.BlackKing
                    )),
                    new State(Side.WHITE, Set.of(), Optional.empty())
            );
            Game promotionGame = new Game(position, GameStatus.ACTIVE, List.of(), Optional.empty());

            assertIllegalPromotion(promotionGame, "e7", "e8", Piece.WhiteKing);
            assertIllegalPromotion(promotionGame, "e7", "e8", Piece.WhitePawn);
        }

        @Test
        @DisplayName("No se permite promocionar a una pieza del color rival")
        void cannotPromoteToOpponentColor() {
            Position position = new Position(
                    new Board(Map.of(
                            Square.of("e1"), Piece.WhiteKing,
                            Square.of("e7"), Piece.WhitePawn,
                            Square.of("h8"), Piece.BlackKing
                    )),
                    new State(Side.WHITE, Set.of(), Optional.empty())
            );
            Game promotionGame = new Game(position, GameStatus.ACTIVE, List.of(), Optional.empty());

            assertIllegalPromotion(promotionGame, "e7", "e8", Piece.BlackQueen);
        }

        @Test
        @DisplayName("No se permite especificar pieza de promoción en un movimiento normal")
        void cannotSpecifyPromotionOnNormalMove() {
            assertIllegalPromotion(game, "e2", "e4", Piece.WhiteQueen);
        }
    }
}
