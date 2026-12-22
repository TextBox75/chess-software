package software.ulpgc.chess.architecture.model.room;

public record Player(String name, int id) {
    @Override
    public String toString() {
        return String.valueOf(this.id);
    }
}
