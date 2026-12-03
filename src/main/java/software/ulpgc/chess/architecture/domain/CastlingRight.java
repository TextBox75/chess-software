package software.ulpgc.chess.architecture.domain;

import java.util.Arrays;

import static software.ulpgc.chess.architecture.domain.File.A;
import static software.ulpgc.chess.architecture.domain.File.H;
import static software.ulpgc.chess.architecture.domain.Rank.R1;
import static software.ulpgc.chess.architecture.domain.Rank.R8;

public enum CastlingRight {
    WHITE_KING_SIDE(Side.WHITE, true, new Square(H, R1), 'K'),
    WHITE_QUEEN_SIDE(Side.WHITE, false, new Square(A, R1), 'Q'),
    BLACK_KING_SIDE(Side.BLACK, true, new Square(H, R8), 'k'),
    BLACK_QUEEN_SIDE(Side.BLACK, false, new Square(A, R8), 'q');

    private final Side side;
    private final boolean kingSide;
    private final Square rookCorner;
    private final char fenSymbol;

    CastlingRight(Side side, boolean kingSide, Square rookCorner, char fenSymbol) {
        this.side = side;
        this.kingSide = kingSide;
        this.rookCorner = rookCorner;
        this.fenSymbol = fenSymbol;
    }

    public static CastlingRight of(Side side, boolean kingSide) {
        return Arrays.stream(values())
                .filter(right -> right.side == side && right.kingSide == kingSide)
                .findFirst()
                .orElseThrow();
    }

    public static CastlingRight fromFenSymbol(char symbol) {
        return Arrays.stream(values())
                .filter(right -> right.fenSymbol == symbol)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Símbolo de enroque FEN no válido: " + symbol));
    }

    public Side side() { return side; }

    /** ¿Este movimiento hace perder este derecho? Mover el rey, o tocar la casilla de la torre (mover o ser capturada). */
    public boolean isLostBy(Move move) {
        boolean ownKingMoved = move.piece().isKing() && move.piece().isOfSide(side);
        boolean rookCornerTouched = move.from().equals(rookCorner) || move.to().equals(rookCorner);
        return ownKingMoved || rookCornerTouched;
    }
}