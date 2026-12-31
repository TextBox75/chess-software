package software.ulpgc.chess.architecture.ports;

import java.util.List;
import java.util.Optional;

public interface Store<T, ID> {
    void save(T object);
    Optional<T> fetch(ID id);
    List<T> fetchAll();
}
