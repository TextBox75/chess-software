package software.ulpgc.chess.architecture.ports;

import java.util.List;

public interface Mapper<R, T> {
    R map(T value);
    List<R> mapAll(List<T> value);
}
