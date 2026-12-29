package software.ulpgc.chess.infrastructure.adapters.serialization;

import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

public class OptionalTypeAdapterFactory implements TypeAdapterFactory {

    @Override
    @SuppressWarnings("unchecked")
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
        if (type.getRawType() != Optional.class) return null; // no, solo Optional

        Type contentType = ((ParameterizedType) type.getType()).getActualTypeArguments()[0];

        TypeAdapter<Object> contentAdapter =
                (TypeAdapter<Object>) gson.getAdapter(TypeToken.get(contentType));

        return (TypeAdapter<T>) new OptionalTypeAdapter<>(contentAdapter);
    }

    private static class OptionalTypeAdapter<C> extends TypeAdapter<Optional<C>> {
        private final TypeAdapter<C> contentAdapter;

        private OptionalTypeAdapter(TypeAdapter<C> contentAdapter) {
            this.contentAdapter = contentAdapter;
        }

        @Override
        public void write(JsonWriter out, Optional<C> optional) throws IOException {
            C content = optional == null ? null : optional.orElse(null);
            contentAdapter.write(out, content);
        }

        @Override
        public Optional<C> read(JsonReader in) throws IOException {
            return Optional.ofNullable(contentAdapter.read(in));
        }
    }
}
