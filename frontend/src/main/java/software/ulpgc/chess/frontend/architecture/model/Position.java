package software.ulpgc.chess.frontend.architecture.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public record Position(Map<Square, Piece> pieces, Side turn) {
    private static final String INITIAL = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w";

    public Position {
        pieces = Map.copyOf(pieces);
    }

    public static Position initial() {
        return fromFen(INITIAL);
    }

    public static Position fromFen(String fen) {
        String[] fields = fen.trim().split("\\s+");
        String[] rows = fields[0].split("/");
        Map<Square, Piece> pieces = new HashMap<>();
        for (int row = 0; row < rows.length; row++) {
            int file = 0;
            for (char symbol : rows[row].toCharArray()) {
                if (Character.isDigit(symbol)) {
                    file += Character.digit(symbol, 10);
                } else {
                    pieces.put(new Square(file++, 7 - row), Piece.of(symbol));
                }
            }
        }
        return new Position(pieces, fields[1].equals("b") ? Side.BLACK : Side.WHITE);
    }

    public Optional<Piece> pieceAt(Square square) {
        return Optional.ofNullable(pieces.get(square));
    }

    public Optional<Square> kingSquare(Side side) {
        Piece king = new Piece(PieceType.KING, side);
        return pieces.entrySet().stream()
                .filter(entry -> entry.getValue().equals(king))
                .map(Map.Entry::getKey)
                .findFirst();
    }

    public boolean isPromotion(Move move) {
        return moves(move, PieceType.PAWN) && (move.to().rank() == 0 || move.to().rank() == 7);
    }

    public boolean isCastling(Move move) {
        return moves(move, PieceType.KING) && Math.abs(move.to().file() - move.from().file()) == 2;
    }

    public boolean isEnPassant(Move move) {
        return moves(move, PieceType.PAWN)
                && move.from().file() != move.to().file()
                && pieceAt(move.to()).isEmpty();
    }

    public boolean isCapture(Move move) {
        return pieceAt(move.to()).isPresent() || isEnPassant(move);
    }

    public Position apply(Move move) {
        Map<Square, Piece> next = new HashMap<>(pieces);
        Piece moving = next.remove(move.from());
        next.put(move.to(), move.promotion().orElse(moving));
        if (isEnPassant(move)) {
            next.remove(new Square(move.to().file(), move.from().rank()));
        }
        if (isCastling(move)) {
            boolean kingSide = move.to().file() > move.from().file();
            int rank = move.from().rank();
            next.put(new Square(kingSide ? 5 : 3, rank), next.remove(new Square(kingSide ? 7 : 0, rank)));
        }
        return new Position(next, turn.opposite());
    }

    private boolean moves(Move move, PieceType type) {
        return pieceAt(move.from()).filter(piece -> piece.is(type)).isPresent();
    }
}
