package tests;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.frontend.architecture.model.*;
import software.ulpgc.chess.frontend.infrastructure.adapters.http.HttpChessService;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class HttpChessServiceTest {
    private HttpServer server;
    private HttpChessService service;
    private String request;
    private int status = 200;
    private String answer = "";

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            request = exchange.getRequestMethod() + " " + exchange.getRequestURI() + " " + body;
            byte[] bytes = answer.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        service = new HttpChessService("http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort());
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    @DisplayName("Traduce el JSON del backend al modelo del frontend")
    void mapsRoom() {
        answer = """
                {"name": "Prueba", "code": "ABCD", "status": "PLAYING",
                 "whitePlayer": {"id": "1", "name": "Ana"}, "blackPlayer": {"id": "2", "name": "Luis"},
                 "game": {"turn": "BLACK", "status": "ACTIVE", "winner": "",
                          "fenPosition": "Q3k3/8/8/8/8/8/8/4K3 b - - 0 1",
                          "moves": [{"from": {"file": "A", "rank": "R7"}, "to": {"file": "A", "rank": "R8"}, "promotion": "WhiteQueen"}]}}
                """;
        Room room = service.findRoom("ABCD");
        assertEquals(List.of(new Move(Square.of("a7"), Square.of("a8"), Optional.of(Piece.of('Q')))), room.game().moves());
        assertTrue(room.game().winner().isEmpty());
        assertTrue(room.isTurnOf(new Player("2", "Luis")));
    }

    @Test
    @DisplayName("Envía el movimiento con la ruta y el cuerpo del contrato")
    void sendsMove() {
        service.play("ABCD", "1", new Move(Square.of("a2"), Square.of("a1"), Optional.of(Piece.of('n'))));
        assertEquals("POST /rooms/ABCD/play {\"from\":\"a2\",\"playerId\":\"1\",\"promotion\":\"n\",\"to\":\"a1\"}", request);
    }

    @Test
    @DisplayName("Conserva el motivo que da el backend al rechazar")
    void keepsReason() {
        status = 409;
        answer = "{\"error\": \"El movimiento no es valido\"}";
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> service.resign("ABCD", "1"));
        assertEquals("El movimiento no es valido", error.getMessage());
    }

    @Test
    @DisplayName("Distingue la falta de conexión de un rechazo")
    void detectsMissingConnection() {
        server.stop(0);
        assertThrows(UncheckedIOException.class, () -> service.listRooms());
    }
}
