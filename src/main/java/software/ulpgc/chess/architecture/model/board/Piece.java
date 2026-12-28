package software.ulpgc.chess.architecture.model.board;

import java.util.Arrays;

import static software.ulpgc.chess.architecture.model.board.Side.*;

public enum Piece {
    WhitePawn('P'),
    WhiteKnight('N'),
    WhiteBishop('B'),
    WhiteRook('R'),
    WhiteQueen('Q'),
    WhiteKing('K'),
    BlackPawn('p'),
    BlackKnight('n'),
    BlackBishop('b'),
    BlackRook('r'),
    BlackQueen('q'),
    BlackKing('k');

    private final char fenSymbol;

    Piece(char fenSymbol) {
        this.fenSymbol = fenSymbol;
    }

    public static Piece fromFenSymbol(char symbol) {
        return Arrays.stream(values())
                .filter(piece -> piece.fenSymbol == symbol)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pieza no encontrada para el símbolo: " + symbol));
    }

    public boolean isKing() {
        return this.name().endsWith("King");
    }

    public boolean isKnight() {
        return this.name().endsWith("Knight");
    }

    public boolean isWhite() {
        return this.name().startsWith("White");
    }

    public boolean isPawn() { return this.name().endsWith("Pawn"); }

    public boolean isRook() { return this.name().endsWith("Rook"); }

    public boolean isBishop() {  return this.name().endsWith("Bishop"); }

    public boolean isQueen() {  return this.name().endsWith("Queen"); }

    public Side side() {
        return isWhite() ? WHITE : BLACK;
    }

    public boolean isOfSide(Side side) {
        return this.isWhite() == (side == WHITE);
    }

    public boolean canPromote(Rank rank) {
        if (!this.isPawn()) return false;
        return this.isWhite() ? rank == Rank.R8 : rank == Rank.R1;
    }

    public Piece defaultPromote() {
        return this.isWhite() ? WhiteQueen : BlackQueen;
    }

    public char getFenSymbol() {
        return fenSymbol;
    }
}