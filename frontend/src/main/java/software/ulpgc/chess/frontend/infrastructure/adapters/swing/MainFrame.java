package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.usecase.UseCases;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.components.FlatButton;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.components.Labels;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.components.Theme;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.views.LobbyView;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.views.ReplayView;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.views.RoomView;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.views.WelcomeView;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

public class MainFrame implements Navigator {
    private final UseCases useCases;
    private final JFrame frame = new JFrame("Salas de ajedrez");
    private final JPanel content = new JPanel(new BorderLayout());
    private final JLabel playerLabel = Labels.text("", Theme.BODY, Color.WHITE);
    private final FlatButton home = FlatButton.onDark("Salas de ajedrez", this::goHome);
    private Player player;
    private View current;

    public MainFrame(UseCases useCases) {
        this.useCases = useCases;
        content.setBackground(Theme.PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        home.component().setFocusable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(header(), BorderLayout.NORTH);
        frame.add(content, BorderLayout.CENTER);
        frame.setMinimumSize(new Dimension(900, 620));
        frame.setSize(1120, 780);
        frame.setLocationByPlatform(true);
    }

    public void open() {
        show(new WelcomeView(useCases, this));
        frame.setVisible(true);
    }

    @Override
    public void enterAs(Player player) {
        this.player = player;
        playerLabel.setText("Juegas como " + player.name());
        frame.setTitle("Salas de ajedrez - " + player.name());
        home.component().setFocusable(true);
        showLobby();
    }

    private void goHome() {
        if (player != null) showLobby();
    }

    @Override
    public void showLobby() {
        show(new LobbyView(useCases, this, player));
    }

    @Override
    public void showRoom(String code) {
        show(new RoomView(useCases, this, player, code));
    }

    @Override
    public void showReplay(String code) {
        show(new ReplayView(useCases, this, code));
    }

    private void show(View view) {
        if (current != null) current.dispose();
        current = view;
        content.removeAll();
        content.add(view.component(), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.INK);
        header.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 36));
        header.add(home.component(), BorderLayout.WEST);
        header.add(playerLabel, BorderLayout.EAST);
        return header;
    }
}
