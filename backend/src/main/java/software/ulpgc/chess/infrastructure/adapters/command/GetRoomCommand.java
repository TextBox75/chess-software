package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.game.Game;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.architecture.ports.Mapper;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.infrastructure.adapters.api.ErrorResponse;
import software.ulpgc.chess.infrastructure.adapters.mapping.GameDto;
import software.ulpgc.chess.infrastructure.adapters.mapping.RoomDto;

import java.util.Optional;

public class GetRoomCommand implements Command {
    private final Context ctx;
    private final Store<Room, String> roomStore;
    private final GenericSerializer serializer;
    private final Mapper<RoomDto, Room> roomToDtoMapper;

    public GetRoomCommand(Store<Room, String> roomStore, Context ctx, GenericSerializer serializer, Mapper<RoomDto, Room> roomToDtoMapper) {
        this.ctx = ctx;
        this.roomStore = roomStore;
        this.serializer = serializer;
        this.roomToDtoMapper = roomToDtoMapper;
    }

    @Override
    public void execute() {
        String code = ctx.pathParam("code");
        Optional<Room> room = roomStore.fetch(code);
        if (room.isEmpty()) {
            ctx.status(404).result(serializer.serialize(new ErrorResponse("No existe la sala " + code)));
            return;
        }
        ctx.result(serializer.serialize(roomToDtoMapper.map(room.get())));
    }
}
