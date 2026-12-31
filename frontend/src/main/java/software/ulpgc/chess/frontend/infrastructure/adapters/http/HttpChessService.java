package software.ulpgc.chess.frontend.infrastructure.adapters.http;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import software.ulpgc.chess.frontend.architecture.model.Move;
import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.Room;
import software.ulpgc.chess.frontend.architecture.ports.ChessService;
import software.ulpgc.chess.frontend.infrastructure.adapters.http.dto.ErrorDto;
import software.ulpgc.chess.frontend.infrastructure.adapters.http.dto.RoomDto;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

public class HttpChessService implements ChessService {
    private final String baseUrl;
    private final RoomDtoMapper mapper = new RoomDtoMapper();
    private final Gson gson = new Gson();
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();

    public HttpChessService(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    @Override
    public Player createPlayer(String name) {
        return gson.fromJson(post("/players", Map.of("name", name)), Player.class);
    }

    @Override
    public Room createRoom(String name, String playerId) {
        return room(post("/rooms", Map.of("name", name, "playerId", playerId)));
    }

    @Override
    public void joinRoom(String code, String playerId) {
        post("/rooms/" + code + "/join", Map.of("playerId", playerId));
    }

    @Override
    public List<Room> listRooms() {
        return Stream.of(gson.fromJson(get("/rooms"), RoomDto[].class)).map(mapper::map).toList();
    }

    @Override
    public Room findRoom(String code) {
        return room(get("/rooms/" + code));
    }

    @Override
    public void play(String code, String playerId, Move move) {
        Map<String, String> body = new TreeMap<>(Map.of(
                "playerId", playerId,
                "from", move.from().toString(),
                "to", move.to().toString()
        ));
        move.promotion().ifPresent(piece -> body.put("promotion", String.valueOf(piece.fenSymbol())));
        post("/rooms/" + code + "/play", body);
    }

    @Override
    public void resign(String code, String playerId) {
        post("/rooms/" + code + "/resign", Map.of("playerId", playerId));
    }

    private Room room(String json) {
        return mapper.map(gson.fromJson(json, RoomDto.class));
    }

    private String get(String path) {
        return send(request(path).GET().build());
    }

    private String post(String path, Map<String, String> body) {
        return send(request(path)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
                .build());
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(Duration.ofSeconds(10));
    }

    private String send(HttpRequest request) {
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) throw new IllegalStateException(reasonIn(response));
            return response.body();
        } catch (IOException e) {
            throw new UncheckedIOException("No hay conexión con el servidor (" + baseUrl + ").", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se ha interrumpido la conexión con el servidor.", e);
        }
    }

    private String reasonIn(HttpResponse<String> response) {
        String unknown = "El servidor ha respondido con un error " + response.statusCode() + ".";
        try {
            ErrorDto dto = gson.fromJson(response.body(), ErrorDto.class);
            return dto == null || dto.error() == null ? unknown : dto.error();
        } catch (JsonSyntaxException e) {
            return unknown;
        }
    }
}
