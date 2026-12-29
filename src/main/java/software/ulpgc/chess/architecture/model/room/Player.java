package software.ulpgc.chess.architecture.model.room;

import java.util.UUID;

public record Player(String name, String id) {

    public static Player create(String name) {
        return new Player(
                name,
                UUID.randomUUID().toString()
        );
    }

    @Override
    public String toString() {
        return String.valueOf(this.id);
    }
}
