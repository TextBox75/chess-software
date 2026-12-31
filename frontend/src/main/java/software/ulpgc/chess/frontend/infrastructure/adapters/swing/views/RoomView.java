package software.ulpgc.chess.frontend.infrastructure.adapters.swing.views;

import software.ulpgc.chess.frontend.architecture.model.*;
import software.ulpgc.chess.frontend.architecture.usecase.JoinRoom.JoinRoomInput;
import software.ulpgc.chess.frontend.architecture.usecase.PlayMove.PlayMoveInput;
import software.ulpgc.chess.frontend.architecture.usecase.Resign.ResignInput;
import software.ulpgc.chess.frontend.architecture.usecase.UseCases;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.Background;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.Navigator;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.Polling;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.Texts;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.View;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.components.*;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.io.UncheckedIOException;
import java.util.Optional;
import java.util.function.Supplier;

import static software.ulpgc.chess.frontend.infrastructure.adapters.swing.components.TableLayout.SIDE_WIDTH;

public class RoomView implements View {
    private static final int REFRESH_MS = 1000;

    private final UseCases useCases;
    private final Navigator navigator;
    private final Player player;
    private final String code;
    private final JPanel component = new JPanel(new BorderLayout(0, 16));
    private final JLabel offline = banner();
    private final Polling<Room> polling;
    private JComponent content;
    private Room room;
    private boolean sending = false;

    private Side side;
    private BoardPanel board;
    private ScoresheetPanel scoresheet;
    private JTextArea status;
    private JTextArea message;

    public RoomView(UseCases useCases, Navigator navigator, Player player, String code) {
        this.useCases = useCases;
        this.navigator = navigator;
        this.player = player;
        this.code = code;
        component.setOpaque(false);
        component.add(offline, BorderLayout.NORTH);
        polling = new Polling<>(REFRESH_MS, () -> useCases.findRoom().execute(code), this::receive, this::fail);
        polling.start();
    }

    @Override
    public JComponent component() {
        return component;
    }

    @Override
    public void dispose() {
        polling.stop();
    }

    private void receive(Room received) {
        offline.setVisible(false);
        boolean stale = room != null && received.game().moves().size() < room.game().moves().size();
        if (!stale && !sending) show(received);
    }

    private void show(Room next) {
        boolean statusChanged = room == null || room.status() != next.status();
        room = next;
        if (statusChanged) build();
        if (board != null) refresh();
        if (room.isFinished()) polling.stop();
    }

    private void build() {
        Optional<Side> mySide = room.sideOf(player);
        board = null;
        if (room.isWaiting()) {
            setContent(mySide.isPresent() ? waitingForRival() : invitation());
        } else if (mySide.isEmpty()) {
            polling.stop();
            setContent(notMyRoom());
        } else {
            side = mySide.get();
            setContent(table());
        }
    }

    private JComponent table() {
        board = new BoardPanel(side, boardState(), this::play).withKeyboard();
        scoresheet = new ScoresheetPanel(room.playerName(Side.WHITE), room.playerName(Side.BLACK));
        message = Labels.error(SIDE_WIDTH);
        status = Labels.wrapped("", Theme.BODY, Theme.INK, SIDE_WIDTH);
        status.setOpaque(true);
        status.setBackground(Theme.PAPER);
        Column panel = new Column(12)
                .with(Labels.wrapped(room.name(), Theme.TITLE, Theme.INK, SIDE_WIDTH))
                .with(Labels.wrapped("Llevas " + Texts.nameOf(side) + " contra " + rivalName(), Theme.BODY, Theme.MUTED, SIDE_WIDTH))
                .with(status)
                .with(message)
                .filledBy(scoresheet.component());
        if (room.isFinished()) {
            panel.withNatural(FlatButton.primary("Reproducir la partida", () -> navigator.showReplay(code)).component());
        } else {
            panel.withNatural(FlatButton.plain("Rendirme", this::resign).component());
        }
        return TableLayout.of(board.component(), panel.component());
    }

    private void refresh() {
        boolean myTurn = room.isTurnOf(player);
        board.update(boardState());
        scoresheet.update(room.game().moves(), room.game().moves().size());
        status.setText(statusText(myTurn));
        status.setFont(myTurn ? Theme.STRONG : Theme.BODY);
        status.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, myTurn ? Theme.MARK : Theme.RULE),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
    }

    private BoardPanel.State boardState() {
        Game game = room.game();
        return new BoardPanel.State(
                game.position(),
                game.lastMove(),
                game.isKingAttacked() ? game.position().kingSquare(game.position().turn()) : Optional.empty(),
                room.isTurnOf(player) && !sending ? Optional.of(side) : Optional.empty()
        );
    }

    private String statusText(boolean myTurn) {
        boolean check = room.game().isKingAttacked();
        if (room.isFinished()) return Texts.resultOf(room.game());
        if (myTurn) return check ? "Estás en jaque. Te toca mover." : "Te toca mover.";
        return check
                ? "Jaque a " + rivalName() + ". Esperando su respuesta."
                : "Esperando a que mueva " + rivalName() + ".";
    }

    private String rivalName() {
        return room.playerName(side.opposite());
    }

    private void play(Move move) {
        Room before = room;
        if (!before.game().position().isPromotion(move)) {
            send(() -> useCases.playMove().execute(new PlayMoveInput(before, player, move)));
            return;
        }
        Dialogs.askPromotion(component, side).map(move::promotingTo).ifPresent(promotion ->
                send(() -> useCases.playMove().execute(new PlayMoveInput(before, player, promotion))));
    }

    private void resign() {
        if (Dialogs.confirmResign(component)) {
            send(() -> useCases.resign().execute(new ResignInput(code, player)));
        }
    }

    private void send(Supplier<Room> action) {
        if (sending || room.isFinished()) return;
        sending = true;
        Labels.showError(message, "");
        refresh();
        Background.run(action, updated -> {
            sending = false;
            offline.setVisible(false);
            show(updated);
        }, error -> {
            sending = false;
            Labels.showError(message, error.getMessage());
            refresh();
        });
    }

    private JComponent waitingForRival() {
        return Messages.of(room.name(), "Pasa este código a tu rival. La partida empieza cuando entre.")
                .withNatural(Labels.text(code, Theme.CODE, Theme.PEN))
                .with(Labels.text("Esperando rival. Llevarás blancas.", Theme.BODY, Theme.MUTED))
                .alignedTop()
                .component();
    }

    private JComponent invitation() {
        JTextArea error = Labels.error(SIDE_WIDTH);
        return Messages.of(room.name(), room.whitePlayer().name() + " está esperando rival.")
                .withNatural(FlatButton.primary("Unirse", () -> Background.run(
                        () -> useCases.joinRoom().execute(new JoinRoomInput(code, player)),
                        this::receive,
                        failure -> Labels.showError(error, failure.getMessage()))).component())
                .with(error)
                .alignedTop()
                .component();
    }

    private JComponent notMyRoom() {
        return Messages.of(room.name(), "Esta sala ya tiene a sus dos jugadores.")
                .withNatural(FlatButton.primary("Ver otras salas", navigator::showLobby).component())
                .alignedTop()
                .component();
    }

    private void fail(RuntimeException error) {
        if (error instanceof UncheckedIOException) {
            offline.setText(error.getMessage() + " Reintentando...");
            offline.setVisible(true);
            return;
        }
        polling.stop();
        board = null;
        setContent(Messages.of("No se puede abrir la sala", error.getMessage())
                .withNatural(FlatButton.primary("Volver a las salas", navigator::showLobby).component())
                .alignedTop()
                .component());
    }

    private void setContent(JComponent next) {
        if (content != null) component.remove(content);
        content = next;
        component.add(content, BorderLayout.CENTER);
        component.revalidate();
        component.repaint();
    }

    private static JLabel banner() {
        JLabel banner = Labels.text("", Theme.BODY, Color.WHITE);
        banner.setOpaque(true);
        banner.setBackground(Theme.RED);
        banner.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        banner.setVisible(false);
        return banner;
    }
}
