package software.ulpgc.chess.frontend.architecture.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record Replay(List<Move> moves, List<Position> positions, int index) {
    public static Replay of(List<Move> moves) {
        return new Replay(moves, positionsAfter(moves), 0);
    }

    static List<Position> positionsAfter(List<Move> moves) {
        List<Position> positions = new ArrayList<>(List.of(Position.initial()));
        moves.forEach(move -> positions.add(positions.getLast().apply(move)));
        return List.copyOf(positions);
    }

    public Position position() {
        return positions.get(index);
    }

    public Optional<Move> lastMove() {
        return index == 0 ? Optional.empty() : Optional.of(moves.get(index - 1));
    }

    public boolean isAtStart() {
        return index == 0;
    }

    public boolean isAtEnd() {
        return index == moves.size();
    }

    public Replay goTo(int index) {
        return new Replay(moves, positions, Math.clamp(index, 0, moves.size()));
    }

    public Replay next() {
        return goTo(index + 1);
    }

    public Replay previous() {
        return goTo(index - 1);
    }

    public Replay toStart() {
        return goTo(0);
    }

    public Replay toEnd() {
        return goTo(moves.size());
    }
}
