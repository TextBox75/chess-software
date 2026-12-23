package software.ulpgc.chess.architecture.model.room.request;

public record PlayRequest(
        String id,
        String from,
        String to
) { }
