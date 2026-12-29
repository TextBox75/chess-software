package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.game.GameStatus;
import software.ulpgc.chess.architecture.model.game.Move;
import software.ulpgc.chess.infrastructure.adapters.serialization.JsonDeserializer;
import software.ulpgc.chess.infrastructure.adapters.serialization.JsonSerializer;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JsonSerializationTest {

    private final JsonSerializer serializer = new JsonSerializer();
    private final JsonDeserializer deserializer = new JsonDeserializer();

    @Nested
    @DisplayName("OptionalTypeAdapterFactory")
    class OptionalAdapterTests {

        record OptionalPieceWrapper(Optional<Piece> promotion) {}

        @Test
        @DisplayName("Serializa Optional presente como su valor directo y lo deserializa igual")
        void roundTripPresentOptional() {
            OptionalPieceWrapper original = new OptionalPieceWrapper(Optional.of(Piece.WhiteQueen));

            String json = serializer.serialize(original);
            assertTrue(json.contains("\"promotion\": \"WhiteQueen\""),
                    "JSON inesperado: " + json);

            OptionalPieceWrapper restored = deserializer.deserialize(json, OptionalPieceWrapper.class);
            assertEquals(Optional.of(Piece.WhiteQueen), restored.promotion());
        }

        @Test
        @DisplayName("Deserializa null o campo ausente como Optional.empty()")
        void deserializesNullAsEmptyOptional() {
            OptionalPieceWrapper fromNull = deserializer.deserialize("{\"promotion\":null}", OptionalPieceWrapper.class);
            assertTrue(fromNull.promotion().isEmpty());

            OptionalPieceWrapper originalEmpty = new OptionalPieceWrapper(Optional.empty());
            String json = serializer.serialize(originalEmpty);
            OptionalPieceWrapper restored = deserializer.deserialize(json, OptionalPieceWrapper.class);

            assertTrue(restored.promotion() == null || restored.promotion().isEmpty());
        }
    }

    @Nested
    @DisplayName("Move (con y sin promoción)")
    class MoveJsonTests {

        @Test
        @DisplayName("Round-trip de un movimiento normal sin promoción")
        void roundTripNormalMove() {
            Move move = new Move(Square.of("e2"), Square.of("e4"), Optional.empty());

            String json = serializer.serialize(move);
            Move restored = deserializer.deserialize(json, Move.class);

            assertEquals(move.from(), restored.from());
            assertEquals(move.to(), restored.to());
            assertTrue(restored.promotion() == null || restored.promotion().isEmpty());
        }

        @Test
        @DisplayName("Round-trip de un movimiento con promoción a Dama")
        void roundTripPromotionMove() {
            Move move = new Move(Square.of("e7"), Square.of("e8"), Optional.of(Piece.WhiteQueen));

            String json = serializer.serialize(move);
            Move restored = deserializer.deserialize(json, Move.class);

            assertEquals(Square.of("e7"), restored.from());
            assertEquals(Square.of("e8"), restored.to());
            assertEquals(Optional.of(Piece.WhiteQueen), restored.promotion());
        }
    }

    @Nested
    @DisplayName("Game completo")
    class GameJsonTests {

        @Test
        @DisplayName("Round-trip del Game inicial conserva estado, turno y ganador vacío")
        void roundTripInitialGame() {
            Game initial = Game.initial();

            String json = serializer.serialize(initial);
            Game restored = deserializer.deserialize(json, Game.class);

            assertEquals(GameStatus.ACTIVE, restored.status());
            assertEquals(Side.WHITE, restored.position().state().side());
            assertTrue(restored.moves().isEmpty());
            assertTrue(restored.winner() == null || restored.winner().isEmpty());
            assertEquals(
                    Optional.of(Piece.WhiteKing),
                    restored.position().board().pieceAt(Square.of("e1"))
            );
        }
    }
}
