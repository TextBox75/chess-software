package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.ports.Deserializer;

public class JSONDeserializer implements Deserializer {
    @Override
    public <T> T deserialize(String serializedObject, Class<T> type) {
        return new Gson().fromJson(serializedObject, type);
    }
}
