package software.ulpgc.chess.frontend.architecture.model;

import java.util.Optional;

public record Room(String name, String code, RoomStatus status, Player whitePlayer, Optional<Player> blackPlayer, Game game) {
    public boolean isWaiting() {
        return status == RoomStatus.WAITING;
    }

    public boolean isPlaying() {
        return status == RoomStatus.PLAYING;
    }

    public boolean isFinished() {
        return status == RoomStatus.FINISHED;
    }

    public Optional<Side> sideOf(Player player) {
        if (whitePlayer.id().equals(player.id())) return Optional.of(Side.WHITE);
        if (blackPlayer.filter(black -> black.id().equals(player.id())).isPresent()) return Optional.of(Side.BLACK);
        return Optional.empty();
    }

    public boolean isTurnOf(Player player) {
        return isPlaying() && sideOf(player).filter(side -> side == game.position().turn()).isPresent();
    }

    public String playerName(Side side) {
        return side == Side.WHITE ? whitePlayer.name() : blackPlayer.map(Player::name).orElse("");
    }
}
