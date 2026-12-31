package software.ulpgc.chess.frontend.infrastructure.adapters.http.dto;

public record MoveDto(SquareDto from, SquareDto to, String promotion) {
    public record SquareDto(String file, String rank) { }
}
