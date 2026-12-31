package software.ulpgc.chess.infrastructure.adapters.command;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.room.Player;
import software.ulpgc.chess.architecture.model.room.Room;
import software.ulpgc.chess.architecture.ports.GenericSerializer;
import software.ulpgc.chess.architecture.ports.Mapper;
import software.ulpgc.chess.infrastructure.adapters.api.request.CreateRoomRequest;
import software.ulpgc.chess.architecture.ports.GenericDeserializer;
import software.ulpgc.chess.architecture.ports.Store;
import software.ulpgc.chess.architecture.usecase.CreateRoomUseCase;
import software.ulpgc.chess.infrastructure.adapters.mapping.RoomDto;
import software.ulpgc.chess.infrastructure.adapters.mapping.RoomToDtoMapper;

public class CreateRoomCommand implements Command {
    private final Context ctx;
    private final Store<Room, String> roomStore;
    private final Store<Player, String> playerStore;
    private final GenericDeserializer deserializer;
    private final GenericSerializer serializer;
    private final Mapper<RoomDto, Room> roomToDtoMapper;

    public CreateRoomCommand(Store<Room, String> roomStore, Store<Player, String> playerStore, Context ctx, GenericDeserializer deserializer, GenericSerializer serializer, Mapper<RoomDto, Room> roomToDtoMapper) {
        this.ctx = ctx;
        this.roomStore = roomStore;
        this.playerStore = playerStore;
        this.deserializer = deserializer;
        this.serializer = serializer;
        this.roomToDtoMapper = roomToDtoMapper;
    }

    @Override
    public void execute() {
        CreateRoomRequest request = deserializer.deserialize(ctx.body(), CreateRoomRequest.class);
        CreateRoomUseCase.CreateRoomInput input = new CreateRoomUseCase.CreateRoomInput(request.name(), request.playerId());
        Room room = new CreateRoomUseCase(this.roomStore, this.playerStore).execute(input);
        ctx.status(201).result(serializer.serialize(roomToDtoMapper.map(room)));
    }
}
