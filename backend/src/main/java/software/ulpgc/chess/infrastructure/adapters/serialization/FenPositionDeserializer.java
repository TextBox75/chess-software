package software.ulpgc.chess.infrastructure.adapters.serialization;

import software.ulpgc.chess.architecture.model.board.*;
import software.ulpgc.chess.architecture.model.game.*;
import software.ulpgc.chess.architecture.ports.ClassDeserializer;

import java.util.*;

public class FenPositionDeserializer implements ClassDeserializer<Position> {
    private final ClassDeserializer<Board> boardDeserializer;
    private final ClassDeserializer<Set<CastlingRight>> castlingDeserializer;

    public FenPositionDeserializer(ClassDeserializer<Board> boardDeserializer, ClassDeserializer<Set<CastlingRight>> castlingDeserializer) {
        this.boardDeserializer = boardDeserializer;
        this.castlingDeserializer = castlingDeserializer;
    }

    @Override
    public Position deserialize(String fen) {
        String[] fields = fen.trim().split("\\s+");
        if (fields.length != 6) {
            throw new IllegalArgumentException("Invalid FEN: " + fen);
        }

        State state = new State(
                parseSide(fields[1]),
                castlingDeserializer.deserialize(fields[2]),
                parseEnPassant(fields[3])
        );

        return new Position(boardDeserializer.deserialize(fields[0]), state);
    }

    private Side parseSide(String side) {
        return switch (side) {
            case "w" -> Side.WHITE;
            case "b" -> Side.BLACK;
            default -> throw new IllegalArgumentException("Invalid side: " + side);
        };
    }

    private Optional<Square> parseEnPassant(String target) {
        if (target.equals("-")) return Optional.empty();

        File file = File.valueOf(target.substring(0, 1).toUpperCase());
        Rank rank = Rank.values()[Character.digit(target.charAt(1), 10) - 1];
        return Optional.of(new Square(file, rank));
    }
}