package software.ulpgc.chess.frontend.infrastructure.adapters.swing.views;

import software.ulpgc.chess.frontend.architecture.model.Replay;
import software.ulpgc.chess.frontend.architecture.model.Room;
import software.ulpgc.chess.frontend.architecture.model.Side;
import software.ulpgc.chess.frontend.architecture.usecase.UseCases;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.Background;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.Navigator;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.Texts;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.View;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.components.*;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import static software.ulpgc.chess.frontend.infrastructure.adapters.swing.components.TableLayout.SIDE_WIDTH;

public class ReplayView implements View {
    private enum Speed {
        LENTA("Lenta", 2000),
        NORMAL("Normal", 1000),
        RAPIDA("Rápida", 400);

        private final String label;
        private final int intervalMs;

        Speed(String label, int intervalMs) {
            this.label = label;
            this.intervalMs = intervalMs;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final Navigator navigator;
    private final JPanel component = new JPanel(new BorderLayout());
    private final Timer timer = new Timer(Speed.NORMAL.intervalMs, e -> advance());
    private final JLabel counter = Labels.text("", Theme.BODY, Theme.INK);
    private final FlatButton first = FlatButton.plain("Inicio", () -> jump(replay().toStart()));
    private final FlatButton previous = FlatButton.plain("Anterior", () -> jump(replay().previous()));
    private final FlatButton next = FlatButton.plain("Siguiente", () -> jump(replay().next()));
    private final FlatButton last = FlatButton.plain("Final", () -> jump(replay().toEnd()));
    private final FlatButton play = FlatButton.primary("Reproducir", this::toggle);
    private BoardPanel board;
    private ScoresheetPanel scoresheet;
    private Replay replay;

    public ReplayView(UseCases useCases, Navigator navigator, String code) {
        this.navigator = navigator;
        component.setOpaque(false);
        Background.run(() -> useCases.findRoom().execute(code), this::build, this::fail);
    }

    @Override
    public JComponent component() {
        return component;
    }

    @Override
    public void dispose() {
        timer.stop();
    }

    private Replay replay() {
        return replay;
    }

    private void build(Room room) {
        replay = Replay.of(room.game().moves());
        board = new BoardPanel(BoardPanel.State.still(replay.position(), replay.lastMove()));
        scoresheet = new ScoresheetPanel(room.playerName(Side.WHITE), room.playerName(Side.BLACK))
                .onSelect(index -> jump(replay.goTo(index)));
        String players = room.playerName(Side.WHITE) + " contra " + room.playerName(Side.BLACK);
        Column side = new Column(12)
                .with(Labels.wrapped(room.name(), Theme.TITLE, Theme.INK, SIDE_WIDTH))
                .with(Labels.wrapped(players + ". " + Texts.resultOf(room.game()), Theme.BODY, Theme.MUTED, SIDE_WIDTH))
                .with(controls())
                .with(info())
                .filledBy(scoresheet.component())
                .withNatural(FlatButton.plain("Volver a las salas", navigator::showLobby).component());
        component.add(TableLayout.of(board.component(), side.component()));
        bind("LEFT", () -> jump(replay.previous()));
        bind("RIGHT", () -> jump(replay.next()));
        show(replay);
        component.revalidate();
    }

    private JComponent controls() {
        JPanel steps = new JPanel(new GridLayout(2, 2, 6, 6));
        steps.setOpaque(false);
        steps.add(first.component());
        steps.add(previous.component());
        steps.add(next.component());
        steps.add(last.component());
        return new Column(6).with(play.component()).with(steps).component();
    }

    private JComponent info() {
        JComboBox<Speed> speeds = new JComboBox<>(Speed.values());
        speeds.setFont(Theme.BODY);
        speeds.setSelectedItem(Speed.NORMAL);
        speeds.addActionListener(e -> changeSpeed((Speed) speeds.getSelectedItem()));
        JLabel label = Labels.text("Velocidad", Theme.BODY, Theme.INK);
        label.setLabelFor(speeds);
        JPanel speed = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        speed.setOpaque(false);
        speed.add(label);
        speed.add(speeds);
        JPanel info = new JPanel(new BorderLayout());
        info.setOpaque(false);
        info.add(counter, BorderLayout.WEST);
        info.add(speed, BorderLayout.EAST);
        return info;
    }

    private void show(Replay next) {
        replay = next;
        board.update(BoardPanel.State.still(replay.position(), replay.lastMove()));
        scoresheet.update(replay.moves(), replay.index());
        counter.setText("Movimiento " + replay.index() + " de " + replay.moves().size());
        first.setEnabled(!replay.isAtStart());
        previous.setEnabled(!replay.isAtStart());
        this.next.setEnabled(!replay.isAtEnd());
        last.setEnabled(!replay.isAtEnd());
        play.setEnabled(!replay.moves().isEmpty());
    }

    private void jump(Replay target) {
        pause();
        show(target);
    }

    private void toggle() {
        if (timer.isRunning()) {
            pause();
            return;
        }
        if (replay.isAtEnd()) show(replay.toStart());
        play.setText("Pausar");
        timer.start();
    }

    private void advance() {
        show(replay.next());
        if (replay.isAtEnd()) pause();
    }

    private void pause() {
        timer.stop();
        play.setText("Reproducir");
    }

    private void changeSpeed(Speed speed) {
        timer.setInitialDelay(speed.intervalMs);
        timer.setDelay(speed.intervalMs);
        if (timer.isRunning()) timer.restart();
    }

    private void bind(String key, Runnable action) {
        component.registerKeyboardAction(e -> action.run(), KeyStroke.getKeyStroke(key), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void fail(RuntimeException error) {
        component.add(Messages.of("No se puede abrir la partida", error.getMessage())
                .withNatural(FlatButton.primary("Volver a las salas", navigator::showLobby).component())
                .alignedTop()
                .component());
        component.revalidate();
    }
}
