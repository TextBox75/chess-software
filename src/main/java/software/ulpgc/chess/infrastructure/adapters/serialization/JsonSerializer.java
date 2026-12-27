package software.ulpgc.chess.infrastructure.adapters.serialization;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.ports.Serializer;

public class JsonSerializer implements Serializer {
    @Override
    public String serialize(Object obj) {
        return new Gson().newBuilder()
                .setPrettyPrinting()
                .registerTypeAdapterFactory(new OptionalTypeAdapterFactory())
                .enableComplexMapKeySerialization()
                .create()
                .toJson(obj);
    }
}
