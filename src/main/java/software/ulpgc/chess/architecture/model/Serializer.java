package software.ulpgc.chess.architecture.model;

import java.util.List;

public interface Serializer<T, R> {
    R toDto(T value);
    List<R> toDtoAll(List<T> value);
}
