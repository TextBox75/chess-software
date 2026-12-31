package software.ulpgc.chess.infrastructure.adapters.serialization;

import software.ulpgc.chess.architecture.model.board.*;
import software.ulpgc.chess.architecture.ports.ClassSerializer;

import java.util.Arrays;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class FenBoardSerializer implements ClassSerializer<Board> {
    private static final Pattern EMPTY_SQUARES = Pattern.compile("1+");

    @Override
    public String serialize(Board board) {
        Rank[] ranks = Rank.values();

        return IntStream.iterate(ranks.length - 1, r -> r >= 0, r -> r - 1)
                .mapToObj(r -> serializeRank(board, ranks[r]))
                .collect(Collectors.joining("/"));
    }

    private String serializeRank(Board board, Rank rank) {
        String squares = Arrays.stream(File.values())
                .map(file -> serializeSquare(board, new Square(file, rank)))
                .collect(Collectors.joining());

        return EMPTY_SQUARES.matcher(squares)
                .replaceAll(match -> String.valueOf(match.group().length()));
    }

    private String serializeSquare(Board board, Square square) {
        return board.pieceAt(square)
                .map(piece -> String.valueOf(piece.getFenSymbol()))
                .orElse("1");
    }
}