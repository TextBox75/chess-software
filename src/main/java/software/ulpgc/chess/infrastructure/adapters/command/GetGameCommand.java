package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.architecture.ports.Mapper;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.infrastructure.adapters.mapping.GameDto;
import software.ulpgc.chess.infrastructure.adapters.mapping.GameToDtoMapper;

import java.util.Optional;

public class GetGameCommand implements Command {
    private final Context ctx;
    private final Store<Room, String> roomStore;
    private final GenericSerializer serializer;
    private final Mapper<GameDto, Game> gameToDtoMapper;

    public GetGameCommand(Store<Room, String> roomStore, Context ctx, GenericSerializer serializer, Mapper<GameDto, Game> gameToDtoMapper) {
        this.ctx = ctx;
        this.roomStore = roomStore;
        this.serializer = serializer;
        this.gameToDtoMapper = gameToDtoMapper;
    }

    @Override
    public void execute() {
        String code = ctx.pathParam("code");
        Optional<Room> room = roomStore.fetch(code);
        room.ifPresent(value -> ctx.result(serializer.serialize(gameToDtoMapper.map(value.game()))));
    }
}
