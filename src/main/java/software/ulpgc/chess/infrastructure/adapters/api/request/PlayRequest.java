package software.ulpgc.chess.infrastructure.adapters.api.request;

public record PlayRequest(
        String id,
        String from,
        String to
) { }
