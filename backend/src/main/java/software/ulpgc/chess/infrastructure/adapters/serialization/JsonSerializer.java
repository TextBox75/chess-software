package software.ulpgc.chess.infrastructure.adapters.serialization;

import com.google.gson.GsonBuilder;
import software.ulpgc.chess.architecture.ports.GenericSerializer;

public class JsonSerializer implements GenericSerializer {
    @Override
    public String serialize(Object value) {
        return new GsonBuilder()
                .setPrettyPrinting()
                .create()
                .toJson(value);
    }
}
