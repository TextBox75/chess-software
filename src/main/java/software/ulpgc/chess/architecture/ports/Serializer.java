package software.ulpgc.chess.architecture.ports;

import java.util.List;

public interface Serializer<T, R> {
    R toDto(T value);
    List<R> toDtoAll(List<T> value);
}
