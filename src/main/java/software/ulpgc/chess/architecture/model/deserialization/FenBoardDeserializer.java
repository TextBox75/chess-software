package software.ulpgc.chess.architecture.model.deserialization;

import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.HashMap;
import java.util.Map;

public class FenBoardDeserializer {
    public static Board deserialize(String value) {
        return deserialize(value.split(" ")[0].split("/"));
    }

    private static Board deserialize(String[] ranks) {
        return new Board(piecesIn(ranks));
    }

    private static Map<Square, Piece> piecesIn(String[] ranks) {
        Map<Square, Piece> map = new HashMap<>();
        int j = 7;
        for (String rank : ranks)
            map.putAll(piecesIn(j--, rank.toCharArray()));
        return map;
    }

    private static Map<Square, Piece> piecesIn(int j, char[] rank) {
        Map<Square, Piece> rankMap = new HashMap<>();
        int i = 0;

        for (char order : rank) {
            if (Character.isLetter(order)) {
                Square square = Square.of(i, j);
                rankMap.put(square, piecesIn(order));
                i++;
            } else if (Character.isDigit(order)) {
                i += Integer.parseInt(String.valueOf(order));
            }
        }
        return rankMap;
    }

    private static Piece piecesIn(char charCharacter) {
        return Piece.fromFenSymbol(charCharacter);
    }
}
