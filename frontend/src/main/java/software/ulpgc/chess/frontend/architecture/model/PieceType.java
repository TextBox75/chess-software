package software.ulpgc.chess.frontend.architecture.model;

import java.util.Arrays;

public enum PieceType {
    KING('k', "R"),
    QUEEN('q', "D"),
    ROOK('r', "T"),
    BISHOP('b', "A"),
    KNIGHT('n', "C"),
    PAWN('p', "");

    private final char fenSymbol;
    private final String letter;

    PieceType(char fenSymbol, String letter) {
        this.fenSymbol = fenSymbol;
        this.letter = letter;
    }

    public String letter() {
        return letter;
    }

    char fenSymbol() {
        return fenSymbol;
    }

    static PieceType of(char symbol) {
        return Arrays.stream(values())
                .filter(type -> type.fenSymbol == Character.toLowerCase(symbol))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pieza desconocida: " + symbol));
    }
}
