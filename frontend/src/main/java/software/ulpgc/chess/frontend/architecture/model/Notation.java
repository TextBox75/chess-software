package software.ulpgc.chess.frontend.architecture.model;

import java.util.List;
import java.util.stream.IntStream;

public class Notation {
    public static List<String> of(List<Move> moves) {
        List<Position> positions = Replay.positionsAfter(moves);
        return IntStream.range(0, moves.size())
                .mapToObj(i -> notate(positions.get(i), moves.get(i)))
                .toList();
    }

    private static String notate(Position position, Move move) {
        if (position.isCastling(move)) {
            return move.to().file() > move.from().file() ? "O-O" : "O-O-O";
        }
        String piece = position.pieceAt(move.from()).map(moving -> moving.type().letter()).orElse("");
        String separator = position.isCapture(move) ? "x" : "-";
        String promotion = move.promotion().map(chosen -> "=" + chosen.type().letter()).orElse("");
        return piece + move.from() + separator + move.to() + promotion;
    }
}
