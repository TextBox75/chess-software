package software.ulpgc.chess.architecture.model.room;

import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class CodeGenerator {
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int CODE_LENGTH = 4;

    public static String generate() {
        Random random = new Random();
        return IntStream.range(0, CODE_LENGTH)
                .mapToObj(i -> String.valueOf(ALPHABET.charAt(random.nextInt(ALPHABET.length()))))
                .collect(Collectors.joining());
    }
}
