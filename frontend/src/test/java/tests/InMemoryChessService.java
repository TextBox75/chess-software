package tests;

import software.ulpgc.chess.frontend.architecture.model.*;
import software.ulpgc.chess.frontend.architecture.ports.ChessService;

import java.util.*;
import java.util.stream.Stream;

class InMemoryChessService implements ChessService {
    private final Map<String, Player> players = new HashMap<>();
    private final Map<String, Room> rooms = new LinkedHashMap<>();

    @Override
    public Player createPlayer(String name) {
        Player player = new Player("player-" + players.size(), name);
        players.put(player.id(), player);
        return player;
    }

    @Override
    public Room createRoom(String name, String playerId) {
        Game game = new Game(Position.initial(), GameStatus.ACTIVE, List.of(), Optional.empty());
        String code = "AAA" + (char) ('A' + rooms.size());
        return save(new Room(name, code, RoomStatus.WAITING, players.get(playerId), Optional.empty(), game));
    }

    @Override
    public void joinRoom(String code, String playerId) {
        Room room = findRoom(code);
        if (!room.isWaiting()) throw new IllegalStateException("La sala no está disponible para unirse.");
        save(new Room(room.name(), code, RoomStatus.PLAYING, room.whitePlayer(), Optional.of(players.get(playerId)), room.game()));
    }

    @Override
    public List<Room> listRooms() {
        return List.copyOf(rooms.values());
    }

    @Override
    public Room findRoom(String code) {
        if (!rooms.containsKey(code)) throw new IllegalStateException("No existe la sala " + code);
        return rooms.get(code);
    }

    @Override
    public void play(String code, String playerId, Move move) {
        Room room = findRoom(code);
        if (!room.isTurnOf(players.get(playerId))) throw new IllegalStateException("No es tu turno.");
        List<Move> moves = Stream.concat(room.game().moves().stream(), Stream.of(move)).toList();
        Game game = new Game(room.game().position().apply(move), GameStatus.ACTIVE, moves, Optional.empty());
        save(new Room(room.name(), code, room.status(), room.whitePlayer(), room.blackPlayer(), game));
    }

    @Override
    public void resign(String code, String playerId) {
        Room room = findRoom(code);
        Side loser = room.sideOf(players.get(playerId)).orElseThrow();
        Game game = new Game(room.game().position(), GameStatus.RESIGNED, room.game().moves(), Optional.of(loser.opposite()));
        save(new Room(room.name(), code, RoomStatus.FINISHED, room.whitePlayer(), room.blackPlayer(), game));
    }

    private Room save(Room room) {
        rooms.put(room.code(), room);
        return room;
    }
}
