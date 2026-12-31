package software.ulpgc.chess.frontend.architecture.usecase;

import software.ulpgc.chess.frontend.architecture.ports.ChessService;

public record UseCases(
        RegisterPlayer registerPlayer,
        CreateRoom createRoom,
        JoinRoom joinRoom,
        ListRooms listRooms,
        FindRoom findRoom,
        PlayMove playMove,
        Resign resign
) {
    public static UseCases with(ChessService service) {
        return new UseCases(
                new RegisterPlayer(service),
                new CreateRoom(service),
                new JoinRoom(service),
                new ListRooms(service),
                new FindRoom(service),
                new PlayMove(service),
                new Resign(service)
        );
    }
}
