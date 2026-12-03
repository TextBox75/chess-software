package software.ulpgc.chess.architecture.domain;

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
        // "-" significa que no queda ningún derecho: conjunto vacío
        return field.chars()
                .filter(symbol -> symbol != '-')
                .mapToObj(symbol -> CastlingRight.fromFenSymbol((char) symbol))
                .collect(toUnmodifiableSet());
    }

    private Optional<Square> enPassantFrom(String field) {
        return field.equals("-") ? Optional.empty() : Optional.of(Square.of(field));
    }
}