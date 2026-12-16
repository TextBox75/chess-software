package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.rules.MoveValidator;
import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static software.ulpgc.chess.architecture.model.game.GameStatus.CHECK;
import static software.ulpgc.chess.architecture.model.game.GameStatus.PLAYING;
import static software.ulpgc.chess.architecture.model.board.Piece.*;
import static software.ulpgc.chess.architecture.model.board.Rank.*;

class PromoteTest {

    // ---- Helpers ----

    private static Position positionOf(Map<Square, Piece> pieces, Side sideToMove) {
        return new Position(
                new Board(pieces),
                new State(sideToMove, CastlingRights.initial(), Optional.empty()));
    }

    /** Construye el Move con la pieza que hay realmente en el origen y lo valida/aplica. */
    private static Position play(Position position, String from, String to) {
        Square origin = Square.of(from);
        Piece piece = position.board().pieces().get(origin);
        return MoveValidator.move(position, new Move(origin, Square.of(to), piece));
    }

    private static Piece at(Position position, String square) {
        return position.board().pieces().get(Square.of(square));
    }

    @Test
    @DisplayName("Unitario: canPromote y defaultPromote en Piece funcionan según color y fila")
    void should_validate_piece_promotion_rules() {
        // Peón blanco solo promociona en R8 a Dama blanca
        assertTrue(WhitePawn.canPromote(R8));
        assertFalse(WhitePawn.canPromote(R7));
        assertFalse(WhitePawn.canPromote(R1));
        assertEquals(WhiteQueen, WhitePawn.defaultPromote());

        // Peón negro solo promociona en R1 a Dama negra
        assertTrue(BlackPawn.canPromote(R1));
        assertFalse(BlackPawn.canPromote(R2));
        assertFalse(BlackPawn.canPromote(R8));
        assertEquals(BlackQueen, BlackPawn.defaultPromote());

        // Otras piezas nunca promocionan
        assertFalse(WhiteKnight.canPromote(R8));
        assertFalse(BlackRook.canPromote(R1));
    }

    @Test
    @DisplayName("Peón blanco corona automáticamente a Dama al avanzar a la octava fila")
    void white_pawn_should_promote_to_queen_on_eighth_rank() {
        Position position = positionOf(Map.of(
                Square.of("a7"), WhitePawn,
                Square.of("e1"), WhiteKing,
                Square.of("e8"), BlackKing
        ), Side.WHITE);

        Position afterMove = play(position, "a7", "a8");

        assertEquals(WhiteQueen, at(afterMove, "a8"));
        assertNull(at(afterMove, "a7"));
    }

    @Test
    @DisplayName("Peón negro corona automáticamente a Dama al avanzar a la primera fila")
    void black_pawn_should_promote_to_queen_on_first_rank() {
        Position position = positionOf(Map.of(
                Square.of("h2"), BlackPawn,
                Square.of("e1"), WhiteKing,
                Square.of("e8"), BlackKing
        ), Side.BLACK);

        Position afterMove = play(position, "h2", "h1");

        assertEquals(BlackQueen, at(afterMove, "h1"));
        assertNull(at(afterMove, "h2"));
    }

    @Test
    @DisplayName("Peón corona correctamente al capturar en diagonal en la última fila")
    void pawn_should_promote_when_capturing_on_promotion_rank() {
        Position position = positionOf(Map.of(
                Square.of("b7"), WhitePawn,
                Square.of("c8"), BlackRook,
                Square.of("e1"), WhiteKing,
                Square.of("e8"), BlackKing
        ), Side.WHITE);

        Position afterCapture = play(position, "b7", "c8");

        assertEquals(WhiteQueen, at(afterCapture, "c8"));
        assertNull(at(afterCapture, "b7"));
        assertEquals(position.board().pieces().size() - 1, afterCapture.board().pieces().size(),
                "La torre capturada debe desaparecer");
    }

    @Test
    @DisplayName("Un peón que avanza a la séptima fila todavía no corona")
    void pawn_should_not_promote_before_last_rank() {
        Position position = positionOf(Map.of(
                Square.of("a6"), WhitePawn,
                Square.of("e1"), WhiteKing,
                Square.of("e8"), BlackKing
        ), Side.WHITE);

        Position afterMove = play(position, "a6", "a7");

        assertEquals(WhitePawn, at(afterMove, "a7"));
    }

    @Test
    @DisplayName("Un peón bloqueado en la fila anterior a la corona no puede avanzar ni coronar")
    void blocked_pawn_should_not_promote() {
        Position position = positionOf(Map.of(
                Square.of("a7"), WhitePawn,
                Square.of("a8"), BlackRook,
                Square.of("e1"), WhiteKing,
                Square.of("e8"), BlackKing
        ), Side.WHITE);

        Position afterMove = play(position, "a7", "a8");

        assertEquals(position, afterMove);
    }

    @Test
    @DisplayName("Tras coronar cambia el turno al otro bando")
    void promotion_should_switch_side() {
        Position position = positionOf(Map.of(
                Square.of("a7"), WhitePawn,
                Square.of("e1"), WhiteKing,
                Square.of("e8"), BlackKing
        ), Side.WHITE);

        Position afterMove = play(position, "a7", "a8");

        assertEquals(Side.BLACK, afterMove.state().side());
    }

    @Test
    @DisplayName("La nueva Dama recién coronada da jaque inmediatamente al rey rival")
    void promoted_pawn_should_immediately_give_check_as_queen() {
        // Al coronar en a8, la nueva dama blanca ataca horizontalmente al rey negro en e8
        Position position = positionOf(Map.of(
                Square.of("a7"), WhitePawn,
                Square.of("e1"), WhiteKing,
                Square.of("e8"), BlackKing
        ), Side.WHITE);

        Game game = new Game(position, PLAYING, ChessClock.initial(), List.of());
        Game afterPromotion = game.play(Square.of("a7"), Square.of("a8"));

        assertEquals(WhiteQueen, at(afterPromotion.position(), "a8"));
        assertEquals(CHECK, afterPromotion.status(), "La dama recién coronada debe dar jaque en la fila 8");
    }
}