package software.ulpgc.chess.frontend.architecture.model;

import java.util.List;

public record RoomLists(List<Room> mine, List<Room> open, List<Room> finished) { }
