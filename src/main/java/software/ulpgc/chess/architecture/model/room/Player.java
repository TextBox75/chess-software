package software.ulpgc.chess.architecture.model.room;

public record Player(String name, int id) {

    public static Player create(String name) {
        return new Player(
                name,
                Math.abs(name.hashCode())
        );
    }

    @Override
    public String toString() {
        return String.valueOf(this.id);
    }
}
