package software.ulpgc.chess.frontend.architecture.usecase;

import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.Room;
import software.ulpgc.chess.frontend.architecture.model.RoomLists;
import software.ulpgc.chess.frontend.architecture.ports.ChessService;

import java.util.List;
import java.util.function.Predicate;

public record ListRooms(ChessService service) implements UseCase<RoomLists, Player> {
    @Override
    public RoomLists execute(Player player) {
        List<Room> newestFirst = service.listRooms().reversed();
        Predicate<Room> isMine = room -> room.sideOf(player).isPresent();
        return new RoomLists(
                filter(newestFirst, isMine.and(room -> !room.isFinished())),
                filter(newestFirst, isMine.negate().and(Room::isWaiting)),
                filter(newestFirst, Room::isFinished)
        );
    }

    private List<Room> filter(List<Room> rooms, Predicate<Room> condition) {
        return rooms.stream().filter(condition).toList();
    }
}
