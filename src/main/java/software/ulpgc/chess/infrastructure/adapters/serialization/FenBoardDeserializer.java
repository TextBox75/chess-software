package software.ulpgc.chess.infrastructure.adapters.serialization;

import software.ulpgc.chess.architecture.model.board.*;
import software.ulpgc.chess.architecture.model.game.*;
import software.ulpgc.chess.architecture.ports.ClassDeserializer;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class FenBoardDeserializer implements ClassDeserializer<Board> {

    @Override
    public Board deserialize(String placement) {
        String[] rows = placement.split("/", -1);
        Rank[] ranks = Rank.values();
        if (rows.length != ranks.length) {
            throw new IllegalArgumentException("Invalid placement: " + placement);
        }

        Map<Square, Piece> pieces = IntStream.range(0, rows.length)
                .boxed()
                .flatMap(i -> parseRank(rows[i], ranks[ranks.length - 1 - i]))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        return new Board(pieces);
    }

    private Stream<Map.Entry<Square, Piece>> parseRank(String row, Rank rank) {
        File[] files = File.values();
        String squares = expand(row);
        if (squares.length() != files.length) {
            throw new IllegalArgumentException("Invalid row: " + row);
        }

        return IntStream.range(0, files.length)
                .filter(i -> squares.charAt(i) != '.')
                .mapToObj(i -> Map.entry(
                        new Square(files[i], rank),
                        parsePiece(squares.charAt(i))));
    }

    private Piece parsePiece(char symbol) {
        return Arrays.stream(Piece.values())
                .filter(piece -> String.valueOf(piece.getFenSymbol()).equals(String.valueOf(symbol)))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid piece: " + symbol));
    }

    private String expand(String row) {
        return row.chars()
                .mapToObj(c -> Character.isDigit(c)
                        ? ".".repeat(Character.digit(c, 10))
                        : Character.toString(c))
                .collect(Collectors.joining());
    }
}