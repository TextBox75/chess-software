package software.ulpgc.chess.infrastructure.adapters.serialization;

import software.ulpgc.chess.architecture.model.game.*;
import software.ulpgc.chess.architecture.ports.ClassDeserializer;

import java.util.*;
import java.util.stream.Collectors;

public class FenCastlingDeserializer implements ClassDeserializer<Set<CastlingRight>> {
    @Override
    public Set<CastlingRight> deserialize(String castling) {
        return Map.of(
                        "K", CastlingRight.WHITE_KING_SIDE,
                        "Q", CastlingRight.WHITE_QUEEN_SIDE,
                        "k", CastlingRight.BLACK_KING_SIDE,
                        "q", CastlingRight.BLACK_QUEEN_SIDE)
                .entrySet().stream()
                .filter(entry -> castling.contains(entry.getKey()))
                .map(Map.Entry::getValue)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(CastlingRight.class)));
    }
}