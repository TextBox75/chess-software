package software.ulpgc.chess.frontend.architecture.model;

public record Square(int file, int rank) {
    public static Square of(String name) {
        return new Square(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    public boolean isDark() {
        return (file + rank) % 2 == 0;
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + file) + (char) ('1' + rank);
    }
}
