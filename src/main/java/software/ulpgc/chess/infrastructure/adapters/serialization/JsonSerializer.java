package software.ulpgc.chess.infrastructure.adapters.serialization;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.ports.GenericSerializer;

public class JsonSerializer implements GenericSerializer {
    @Override
    public String serialize(Object value) {
        return new Gson().newBuilder()
                .setPrettyPrinting()
                .registerTypeAdapterFactory(new OptionalTypeAdapterFactory())
                .enableComplexMapKeySerialization()
                .create()
                .toJson(value);
    }
}
