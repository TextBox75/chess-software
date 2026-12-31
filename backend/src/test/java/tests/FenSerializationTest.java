package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.CastlingRight;
import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.game.Position;
import software.ulpgc.chess.architecture.model.game.State;
import software.ulpgc.chess.infrastructure.adapters.serialization.*;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FenSerializationTest {

    private final FenPositionSerializer serializer = new FenPositionSerializer(
            new FenBoardSerializer(),
            new FenCastlingSerializer()
    );

    private final FenPositionDeserializer deserializer = new FenPositionDeserializer(
            new FenBoardDeserializer(),
            new FenCastlingDeserializer()
    );

    private String toFen(Position position) {
        return serializer.serialize(position);
    }

    private Position fromFen(String fen) {
        return deserializer.deserialize(fen);
    }

    @Nested
    @DisplayName("Posiciones estándar y campos completos")
    class StandardPositionsTests {

        @Test
        @DisplayName("Serializa la posición inicial con los 6 campos estándar (0 1)")
        void serializesInitialPosition() {
            Position initial = Game.initial().position();
            assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1", toFen(initial));
        }

        @Test
        @DisplayName("Deserializa la posición inicial correctamente")
        void deserializesInitialPosition() {
            String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
            Position position = fromFen(fen);

            assertEquals(Side.WHITE, position.state().side());
            assertEquals(CastlingRight.all(), position.state().castlingRights());
            assertTrue(position.state().enPassantTarget().isEmpty());
            assertEquals(Optional.of(Piece.WhiteKing), position.board().pieceAt(Square.of("e1")));
            assertEquals(Optional.of(Piece.BlackKing), position.board().pieceAt(Square.of("e8")));
            assertEquals(Optional.of(Piece.WhitePawn), position.board().pieceAt(Square.of("a2")));
            assertEquals(Optional.of(Piece.BlackPawn), position.board().pieceAt(Square.of("h7")));
        }

        @Test
        @DisplayName("Round-trip: serializar y deserializar devuelve el mismo FEN tras e2-e4")
        void roundTripAfterE4WithEnPassant() {
            String fen = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1";
            Position position = fromFen(fen);

            assertEquals(Side.BLACK, position.state().side());
            assertEquals(Optional.of(Square.of("e3")), position.state().enPassantTarget());
            assertEquals(Optional.of(Piece.WhitePawn), position.board().pieceAt(Square.of("e4")));
            assertTrue(position.board().pieceAt(Square.of("e2")).isEmpty());

            assertEquals(fen, toFen(position));
        }
    }

    @Nested
    @DisplayName("Tablero: filas vacías y agrupación de huecos")
    class BoardEncodingTests {

        @Test
        @DisplayName("Agrupa correctamente casillas vacías consecutivas en los extremos y en el centro")
        void compressesEmptySquaresProperly() {
            Position position = new Position(
                    new Board(Map.of(
                            Square.of("e1"), Piece.WhiteKing,
                            Square.of("e8"), Piece.BlackKing,
                            Square.of("a4"), Piece.WhiteRook,
                            Square.of("h4"), Piece.BlackBishop
                    )),
                    new State(Side.WHITE, Set.of(), Optional.empty())
            );

            assertEquals("4k3/8/8/8/R6b/8/8/4K3 w - - 0 1", toFen(position));
        }

        @Test
        @DisplayName("Tablero completamente vacío produce 8/8/8/8/8/8/8/8")
        void emptyBoardProducesAllEights() {
            Position empty = new Position(
                    new Board(Map.of()),
                    new State(Side.WHITE, Set.of(), Optional.empty())
            );

            assertEquals("8/8/8/8/8/8/8/8 w - - 0 1", toFen(empty));
        }
    }

    @Nested
    @DisplayName("Derechos de enroque (FenCastling)")
    class CastlingFieldTests {

        @Test
        @DisplayName("Sin derechos de enroque se serializa como '-'")
        void noCastlingRightsSerializesAsDash() {
            Position position = new Position(
                    new Board(Map.of(
                            Square.of("e1"), Piece.WhiteKing,
                            Square.of("e8"), Piece.BlackKing
                    )),
                    new State(Side.WHITE, Set.of(), Optional.empty())
            );

            assertEquals("-", toFen(position).split(" ")[2]);
        }

        @Test
        @DisplayName("Derechos parciales respetan el orden estándar KQkq")
        void partialCastlingRightsKeepStandardOrder() {
            Position position = new Position(
                    new Board(Map.of(
                            Square.of("e1"), Piece.WhiteKing,
                            Square.of("e8"), Piece.BlackKing
                    )),
                    new State(Side.BLACK,
                            Set.of(CastlingRight.BLACK_QUEEN_SIDE, CastlingRight.WHITE_KING_SIDE),
                            Optional.empty())
            );

            String[] parts = toFen(position).split(" ");
            assertEquals("b", parts[1]);
            assertEquals("Kq", parts[2]);
            assertEquals("-", parts[3]);
        }

        @Test
        @DisplayName("Deserializa todos los subconjuntos habituales de enroque")
        void deserializesVariousCastlingStrings() {
            Position p1 = fromFen("4k3/8/8/8/8/8/8/4K3 w Qk - 0 1");
            assertEquals(Set.of(CastlingRight.WHITE_QUEEN_SIDE, CastlingRight.BLACK_KING_SIDE),
                    p1.state().castlingRights());

            Position p2 = fromFen("4k3/8/8/8/8/8/8/4K3 w - - 0 1");
            assertTrue(p2.state().castlingRights().isEmpty());
        }
    }

    @Nested
    @DisplayName("Casos inválidos")
    class InvalidFenTests {

        @Test
        @DisplayName("Lanza IllegalArgumentException si el FEN no tiene exactamente 6 campos")
        void throwsOnMalformedFen() {
            assertThrows(IllegalArgumentException.class, () -> fromFen(""));
            assertThrows(IllegalArgumentException.class, () -> fromFen("8/8/8/8/8/8/8/8"));
            assertThrows(IllegalArgumentException.class, () -> fromFen("8/8/8/8/8/8/8/8 w - -"));
        }

        @Test
        @DisplayName("Lanza excepción si una fila no suma 8 casillas o tiene un carácter inválido")
        void throwsOnInvalidBoardRow() {
            assertThrows(IllegalArgumentException.class,
                    () -> fromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBN w KQkq - 0 1"));
            assertThrows(IllegalArgumentException.class,
                    () -> fromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/XNBQKBNR w KQkq - 0 1"));
        }

        @Test
        @DisplayName("Lanza excepción si el turno o la casilla de en passant no son válidos")
        void throwsOnInvalidStateFields() {
            assertThrows(IllegalArgumentException.class,
                    () -> fromFen("4k3/8/8/8/8/8/8/4K3 x - - 0 1"));
            assertThrows(IllegalArgumentException.class,
                    () -> fromFen("4k3/8/8/8/8/8/8/4K3 w - z9 0 1"));
        }
    }
}