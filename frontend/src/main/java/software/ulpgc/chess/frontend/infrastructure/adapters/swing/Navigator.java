package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import software.ulpgc.chess.frontend.architecture.model.Player;

public interface Navigator {
    void enterAs(Player player);

    void showLobby();

    void showRoom(String code);

    void showReplay(String code);
}
