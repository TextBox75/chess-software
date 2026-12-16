package software.ulpgc.chess.architecture.model.deserialization;

import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.game.State;

import java.util.Optional;
import java.util.Set;

import static java.util.stream.Collectors.toUnmodifiableSet;

public class FenStateDeserializer {

    public State deserialize(String sideField, String castlingField, String enPassantField) {
        return new State(sideFrom(sideField), rightsFrom(castlingField), enPassantFrom(enPassantField));
    }

    private Side sideFrom(String field) {
        return switch (field) {
            case "w" -> Side.WHITE;
            case "b" -> Side.BLACK;
            default -> throw new IllegalArgumentException("Turno FEN no válido: " + field);
        };
    }

    private Set<CastlingRight> rightsFrom(String field) {
        return field.chars()
                .filter(symbol -> symbol != '-')
                .mapToObj(symbol -> CastlingRight.fromFenSymbol((char) symbol))
                .collect(toUnmodifiableSet());
    }

    private Optional<Square> enPassantFrom(String field) {
        return field.equals("-") ? Optional.empty() : Optional.of(Square.of(field));
    }
}