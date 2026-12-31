package software.ulpgc.chess.infrastructure.adapters.serialization;

import software.ulpgc.chess.architecture.model.game.CastlingRight;
import software.ulpgc.chess.architecture.ports.ClassSerializer;

import java.util.Set;

public class FenCastlingSerializer implements ClassSerializer<Set<CastlingRight>> {
    @Override
    public String serialize(Set<CastlingRight> rights) {
        if (rights == null || rights.isEmpty()) return "-";

        StringBuilder sb = new StringBuilder();
        if (rights.contains(CastlingRight.WHITE_KING_SIDE))  sb.append('K');
        if (rights.contains(CastlingRight.WHITE_QUEEN_SIDE)) sb.append('Q');
        if (rights.contains(CastlingRight.BLACK_KING_SIDE))  sb.append('k');
        if (rights.contains(CastlingRight.BLACK_QUEEN_SIDE)) sb.append('q');
        return sb.isEmpty() ? "-" : sb.toString();
    }
}
