package software.ulpgc.chess.architecture.usecase;

import software.ulpgc.chess.architecture.domain.RoomEngine;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.Store;

public record ResignUseCase(Store<Room, String> roomStore, Store<Player, String> playerStore) implements UseCase<Room, ResignUseCase.ResignInput> {

    public record ResignInput(String playerId, String code) {}

    @Override
    public Room execute(ResignInput input) {
        Room room = roomStore.fetch(input.code())
                .orElseThrow(() -> new IllegalArgumentException("Room not found"));

        Player player = playerStore.fetch(input.playerId())
                .orElseThrow(() -> new IllegalArgumentException("Player not found"));

        if (!isParticipant(room, player)) {
            throw new IllegalArgumentException("Player doesn't belong to this room");
        }

        Side resigningSide = room.whitePlayer().id().equals(player.id()) ? Side.WHITE : Side.BLACK;

        Room updated = new RoomEngine(room).resign(resigningSide);
        roomStore.save(updated);
        return updated;
    }

    private boolean isParticipant(Room room, Player player) {
        boolean isWhite = room.whitePlayer().id().equals(player.id());
        boolean isBlack = room.blackPlayer()
                .map(black -> black.id().equals(player.id()))
                .orElse(false);

        return isWhite || isBlack;
    }
}
