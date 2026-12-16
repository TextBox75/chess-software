package software.ulpgc.chess.architecture.model.board;

import java.util.Arrays;
import java.util.List;

public record Square(File file, Rank rank) {
    public static Square from(File file, Rank rank) {
        return new Square(file, rank);
    }

    public static Square of(String value) {
        return new Square(fileIn(value), rankIn(value));
    }

    public static Square of(int i, int j) {
        return new Square(File.values()[i], Rank.values()[j]);
    }

    public static Square at(File file, Rank rank) {
        return new Square(file, rank);
    }

    public static Square at(int file, int rank) {
        return Square.at(File.values()[file], Rank.values()[rank]);
    }

    public static Square at(String value) {
        File file = File.of(value.charAt(0));
        Rank rank = Rank.of(value.charAt(1));
        return new Square(file, rank);
    }

    public static List<Square> allSquares() {
        return Arrays.stream(File.values())
                .flatMap(file -> Arrays.stream(Rank.values()).map(rank -> new Square(file, rank)))
                .toList();
    }

    private static File fileIn(String value) {
        return fileIn(value.charAt(0));
    }

    private static File fileIn(char c) {
        return Arrays.stream(File.values())
                .filter(file -> file.symbol() == c)
                .findFirst()
                .orElse(null);
    }

    private static Rank rankIn(String value) {
        return rankIn(value.charAt(1));
    }

    private static Rank rankIn(char c) {
        return Arrays.stream(Rank.values())
                .filter(rank -> rank.symbol() == c)
                .findFirst()
                .orElse(null);
    }

    public int fileIndex() {
        return file.ordinal();
    }

    public int rankIndex() {
        return rank.ordinal();
    }

    public Square towards(Square to) {
        if (this.equals(to)) return this;
        int fileStep = Integer.compare(to.fileIndex(), this.fileIndex());
        int rankStep = Integer.compare(to.rankIndex(), this.rankIndex());
        return Square.at(this.fileIndex() + fileStep, this.rankIndex() + rankStep);
    }
}