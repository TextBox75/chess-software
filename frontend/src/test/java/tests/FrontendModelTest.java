package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.frontend.architecture.model.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class FrontendModelTest {
    private static Move move(String text) {
        return new Move(Square.of(text.substring(0, 2)), Square.of(text.substring(2, 4)));
    }

    private static List<Move> moves(String text) {
        return Stream.of(text.split(" ")).map(FrontendModelTest::move).toList();
    }

    private static Optional<Piece> piece(char symbol) {
        return Optional.of(Piece.of(symbol));
    }

    @Test
    @DisplayName("Lee la posición y el turno de un FEN")
    void readsFen() {
        Position position = Position.fromFen("4k3/8/8/8/4P3/8/8/4K3 b - e3 0 1");
        assertEquals(piece('P'), position.pieceAt(Square.of("e4")));
        assertTrue(position.pieceAt(Square.of("e5")).isEmpty());
        assertEquals(Side.BLACK, position.turn());
        assertEquals(Optional.of(Square.of("e8")), position.kingSquare(Side.BLACK));
    }

    @Test
    @DisplayName("El enroque mueve también la torre")
    void castlingMovesTheRook() {
        Position after = Position.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1").apply(move("e1g1")).apply(move("e8c8"));
        assertEquals(piece('R'), after.pieceAt(Square.of("f1")));
        assertTrue(after.pieceAt(Square.of("h1")).isEmpty());
        assertEquals(piece('r'), after.pieceAt(Square.of("d8")));
        assertTrue(after.pieceAt(Square.of("a8")).isEmpty());
    }

    @Test
    @DisplayName("La captura al paso retira el peón rival")
    void enPassantRemovesThePawn() {
        Position after = Position.fromFen("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1").apply(move("e5d6"));
        assertTrue(after.pieceAt(Square.of("d5")).isEmpty());
        assertEquals(piece('P'), after.pieceAt(Square.of("d6")));
    }

    @Test
    @DisplayName("La coronación cambia el peón por la pieza elegida")
    void promotionReplacesThePawn() {
        Position position = Position.fromFen("4k3/P7/8/8/8/8/8/4K3 w - - 0 1");
        assertTrue(position.isPromotion(move("a7a8")));
        assertEquals(piece('N'), position.apply(move("a7a8").promotingTo(Piece.of('N'))).pieceAt(Square.of("a8")));
    }

    @Test
    @DisplayName("La repetición avanza, retrocede y no se sale de los límites")
    void replayStaysWithinBounds() {
        Replay start = Replay.of(moves("e2e4 e7e5 g1f3"));
        assertTrue(start.previous().isAtStart());
        assertEquals(piece('P'), start.next().position().pieceAt(Square.of("e4")));
        assertEquals(Position.initial(), start.next().previous().position());
        assertTrue(start.toEnd().next().isAtEnd());
        assertEquals(Optional.of(move("e7e5")), start.goTo(2).lastMove());
    }

    @Test
    @DisplayName("Escribe la notación en español")
    void writesNotation() {
        assertEquals(
                List.of("e2-e4", "d7-d5", "e4xd5", "Cg8-f6", "Cg1-f3", "Cf6xd5", "Af1-b5", "c7-c6", "O-O"),
                Notation.of(moves("e2e4 d7d5 e4d5 g8f6 g1f3 f6d5 f1b5 c7c6 e1g1")));
    }
}
