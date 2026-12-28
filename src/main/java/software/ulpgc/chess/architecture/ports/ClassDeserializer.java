package software.ulpgc.chess.architecture.ports;

public interface ClassDeserializer<R> {
    R deserialize(String value);
}
