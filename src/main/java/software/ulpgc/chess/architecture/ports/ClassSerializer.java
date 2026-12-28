package software.ulpgc.chess.architecture.ports;

public interface ClassSerializer<T> {
    String serialize(T value);
}
