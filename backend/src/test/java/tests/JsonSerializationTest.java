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
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Mapper;
import software.ulpgc.chess.infrastructure.adapters.mapping.DtoToGameMapper;
import software.ulpgc.chess.infrastructure.adapters.mapping.GameDto;
import software.ulpgc.chess.infrastructure.adapters.mapping.GameToDtoMapper;
import software.ulpgc.chess.infrastructure.adapters.mapping.RoomToDtoMapper;
import software.ulpgc.chess.infrastructure.adapters.serialization.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JsonSerializationTest {

    private final JsonSerializer serializer = new JsonSerializer();
    private final JsonDeserializer deserializer = new JsonDeserializer();
    private final Mapper<GameDto, Game> gameToDtoMapper = new GameToDtoMapper(
            new FenPositionSerializer(new FenBoardSerializer(), new FenCastlingSerializer()));
    private final Mapper<Game, GameDto> dtoToGameMapper = new DtoToGameMapper(
            new FenPositionDeserializer(new FenBoardDeserializer(), new FenCastlingDeserializer()));

    private String toJson(Game game) {
        return serializer.serialize(gameToDtoMapper.map(game));
    }

    private Game fromJson(String json) {
        return dtoToGameMapper.map(deserializer.deserialize(json, GameDto.class));
    }

    private Game gameWith(Move move) {
        Game initial = Game.initial();
        return new Game(initial.position(), initial.status(), List.of(move), initial.winner());
    }

    @Nested
    @DisplayName("Move (con y sin promoción)")
    class MoveJsonTests {

        @Test
        @DisplayName("Round-trip de un movimiento normal sin promoción")
        void roundTripNormalMove() {
            Move move = new Move(Square.of("e2"), Square.of("e4"));

            String json = toJson(gameWith(move));

            assertFalse(json.contains("promotion"), "JSON inesperado: " + json);
            assertEquals(List.of(move), fromJson(json).moves());
        }

        @Test
        @DisplayName("Round-trip de un movimiento con promoción a Dama")
        void roundTripPromotionMove() {
            Move move = new Move(Square.of("e7"), Square.of("e8"), Optional.of(Piece.WhiteQueen));

            String json = toJson(gameWith(move));

            assertTrue(json.contains("\"promotion\": \"WhiteQueen\""), "JSON inesperado: " + json);
            assertEquals(List.of(move), fromJson(json).moves());
        }

        @Test
        @DisplayName("Una promoción null se lee como Optional.empty()")
        void readsNullPromotionAsEmpty() {
            String json = """
                    {"turn": "BLACK", "status": "ACTIVE", "winner": "",
                     "fenPosition": "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
                     "moves": [{"from": {"file": "E", "rank": "R2"}, "to": {"file": "E", "rank": "R4"}, "promotion": null}]}
                    """;

            assertEquals(List.of(new Move(Square.of("e2"), Square.of("e4"))), fromJson(json).moves());
        }
    }

    @Nested
    @DisplayName("Game completo")
    class GameJsonTests {

        @Test
        @DisplayName("Round-trip del Game inicial conserva estado, turno y ganador vacío")
        void roundTripInitialGame() {
            Game restored = fromJson(toJson(Game.initial()));

            assertEquals(GameStatus.ACTIVE, restored.status());
            assertEquals(Side.WHITE, restored.position().state().side());
            assertTrue(restored.moves().isEmpty());
            assertTrue(restored.winner().isEmpty());
            assertEquals(
                    Optional.of(Piece.WhiteKing),
                    restored.position().board().pieceAt(Square.of("e1"))
            );
        }
    }

    @Nested
    @DisplayName("Room")
    class RoomJsonTests {

        @Test
        @DisplayName("Una sala en espera se serializa sin blackPlayer")
        void waitingRoomHasNoBlackPlayer() {
            Room room = Room.initial("Prueba", Player.create("Ana"));

            String json = serializer.serialize(new RoomToDtoMapper(gameToDtoMapper).map(room));

            assertTrue(json.contains("\"whitePlayer\""));
            assertFalse(json.contains("blackPlayer"));
        }
    }
}
