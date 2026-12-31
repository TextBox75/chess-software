package software.ulpgc.chess.frontend.architecture.model;

public record Piece(PieceType type, Side side) {
    public static Piece of(char fenSymbol) {
        return new Piece(PieceType.of(fenSymbol), Character.isUpperCase(fenSymbol) ? Side.WHITE : Side.BLACK);
    }

    public char fenSymbol() {
        return side == Side.WHITE ? Character.toUpperCase(type.fenSymbol()) : type.fenSymbol();
    }

    public boolean is(PieceType type) {
        return this.type == type;
    }
}
