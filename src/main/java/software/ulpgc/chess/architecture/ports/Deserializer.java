package software.ulpgc.chess.architecture.ports;

public interface Deserializer {
    <T> T deserialize(String serializedObject, Class<T> type);
}