package software.ulpgc.chess.infrastructure.adapters.api.request;

public record PlayRequest(
        String playerId,
        String from,
        String to,
        String promotion
) { }
