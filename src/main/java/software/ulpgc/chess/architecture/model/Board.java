package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.Map;
import java.util.Optional;

public record Board(Map<Square, Piece> pieces) {

    public Board(Map<Square, Piece> pieces) {
        this.pieces = Map.copyOf(pieces);
    }

    public boolean isPathClear(Square from, Square to) {
        if (from.equals(to)) return true;
        return pieceAt(from.towards(to)).isEmpty() && isPathClear(from.towards(to), to);
    }

    public boolean isInCheck(Side side) {
        Square kingSquare = findKingSquare(side);
        return isSquareAttacked(kingSquare, side.opposite());
    }

    public boolean isSquareAttacked(Square targetSquare, Side attackingSide) {
        return pieces.entrySet().stream()
                .filter(entry -> entry.getValue().isOfSide(attackingSide))
                .anyMatch(entry -> {
                    Square originSquare = entry.getKey();
                    Piece piece = entry.getValue();

                    Move move = new Move(originSquare, targetSquare, piece);

                    return piece.getBehaviour().isAttackValid(originSquare, targetSquare)
                            && isPathClear(move);
                });
    }

    public Optional<Piece> pieceAt(Square square) {
        return Optional.ofNullable(pieces.get(square));
    }

    private Square findKingSquare(Side side) {
        return pieces.entrySet().stream()
                .filter(entry -> entry.getValue().isKing() && entry.getValue().isOfSide(side))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Rey no encontrado en el tablero"));
    }
}
