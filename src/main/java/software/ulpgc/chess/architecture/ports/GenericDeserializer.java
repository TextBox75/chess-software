package software.ulpgc.chess.architecture.ports;

public interface GenericDeserializer {
    <T> T deserialize(String serializedObject, Class<T> type);
}