package software.ulpgc.chess.infrastructure.adapters.serialization;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.ports.GenericDeserializer;

public class JsonDeserializer implements GenericDeserializer {
    @Override
    public <T> T deserialize(String serializedObject, Class<T> type) {
        return new Gson().newBuilder()
                .registerTypeAdapterFactory(new OptionalTypeAdapterFactory())
                .enableComplexMapKeySerialization()
                .create()
                .fromJson(serializedObject, type);
    }
}
