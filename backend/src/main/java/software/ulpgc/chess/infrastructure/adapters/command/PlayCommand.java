package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.infrastructure.adapters.api.request.PlayRequest;
import software.ulpgc.chess.architecture.ports.GenericDeserializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.architecture.usecase.PlayUseCase;

import java.util.Optional;

public class PlayCommand implements Command {

    private final Context ctx;
    private final Store<Room, String> roomStore;
    private final Store<Player, String> playerStore;
    private final GenericDeserializer deserializer;

    public PlayCommand(Store<Room, String> roomStore, Store<Player, String> playerStore, Context ctx, GenericDeserializer deserializer) {
        this.ctx = ctx;
        this.roomStore = roomStore;
        this.playerStore = playerStore;
        this.deserializer = deserializer;
    }

    @Override
    public void execute() {
        PlayRequest body = deserializer.deserialize(ctx.body(), PlayRequest.class);
        String code = ctx.pathParam("code");
        PlayUseCase.PlayInput input = new PlayUseCase.PlayInput(body.playerId(), code, Square.of(body.from()), Square.of(body.to()), promotionIn(body));
        new PlayUseCase(roomStore, playerStore).execute(input);
    }

    private Optional<Piece> promotionIn(PlayRequest body) {
        return body.promotion() == null || body.promotion().isEmpty()
                ? Optional.empty()
                : Optional.of(Piece.fromFenSymbol(body.promotion().charAt(0)));
    }
}
