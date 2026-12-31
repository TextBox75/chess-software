package software.ulpgc.chess.frontend.infrastructure.adapters.swing.views;

import software.ulpgc.chess.frontend.architecture.model.Player;
import software.ulpgc.chess.frontend.architecture.model.Room;
import software.ulpgc.chess.frontend.architecture.model.RoomLists;
import software.ulpgc.chess.frontend.architecture.usecase.CreateRoom.CreateRoomInput;
import software.ulpgc.chess.frontend.architecture.usecase.JoinRoom.JoinRoomInput;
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
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.function.Function;

public class LobbyView implements View {
    private static final int REFRESH_MS = 3000;
    private static final int FORMS_WIDTH = 320;
    private static final int LISTS_WIDTH = 560;

    private final UseCases useCases;
    private final Navigator navigator;
    private final Player player;
    private final JPanel component = new JPanel(new BorderLayout(56, 0));
    private final JPanel lists = new JPanel(new BorderLayout());
    private final JTextArea notice = Labels.error(LISTS_WIDTH);
    private final Polling<RoomLists> polling;
    private RoomLists shown;

    public LobbyView(UseCases useCases, Navigator navigator, Player player) {
        this.useCases = useCases;
        this.navigator = navigator;
        this.player = player;
        lists.setOpaque(false);
        component.setOpaque(false);
        component.add(forms(), BorderLayout.WEST);
        component.add(scrollable(new Column(12).with(notice).with(lists).alignedTop().component()), BorderLayout.CENTER);
        polling = new Polling<>(REFRESH_MS, () -> useCases.listRooms().execute(player), this::show, this::fail);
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

    private JComponent forms() {
        JComponent forms = new Column(24)
                .with(Labels.text("Nueva partida", Theme.TITLE, Theme.INK))
                .with(new TextForm<>("Nombre de la sala", "Crear sala", FORMS_WIDTH,
                        name -> useCases.createRoom().execute(new CreateRoomInput(name, player)),
                        room -> navigator.showRoom(room.code())).component())
                .with(new TextForm<>("Código de una sala", "Unirse", FORMS_WIDTH,
                        code -> useCases.joinRoom().execute(new JoinRoomInput(code, player)),
                        room -> navigator.showRoom(room.code())).component())
                .alignedTop()
                .component();
        forms.setPreferredSize(new Dimension(FORMS_WIDTH, 0));
        return forms;
    }

    private JScrollPane scrollable(JComponent content) {
        JScrollPane scroll = new JScrollPane(content, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        return scroll;
    }

    private void show(RoomLists rooms) {
        Labels.showError(notice, "");
        if (rooms.equals(shown)) return;
        shown = rooms;
        Column column = new Column(24);
        if (!rooms.mine().isEmpty()) {
            column.with(section("Tus partidas en curso", rooms.mine(), "", room ->
                    FlatButton.plain(room.isWaiting() ? "Volver a la sala" : "Seguir jugando", () -> navigator.showRoom(room.code()))));
        }
        column.with(section("Salas esperando rival", rooms.open(),
                "Ahora mismo no hay ninguna. Crea una y comparte su código.", room ->
                        FlatButton.plain("Unirse", () -> join(room))));
        column.with(section("Partidas terminadas", rooms.finished(),
                "Aquí aparecerán las partidas acabadas para verlas jugada a jugada.", room ->
                        FlatButton.plain("Reproducir", () -> navigator.showReplay(room.code()))));
        lists.removeAll();
        lists.add(column.component());
        lists.revalidate();
        lists.repaint();
    }

    private JComponent section(String title, List<Room> rooms, String emptyText, Function<Room, FlatButton> action) {
        Column section = new Column(8).with(Labels.text(title, Theme.SUBTITLE, Theme.INK));
        if (rooms.isEmpty()) {
            return section.with(Labels.wrapped(emptyText, Theme.BODY, Theme.MUTED, LISTS_WIDTH)).component();
        }
        Column rows = new Column(0);
        rows.component().setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, Theme.INK));
        rooms.forEach(room -> rows.with(row(room, action.apply(room))));
        return section.with(rows.component()).component();
    }

    private JComponent row(Room room, FlatButton action) {
        JLabel code = Labels.text(room.code(), Theme.SUBTITLE, Theme.PEN);
        code.setPreferredSize(new Dimension(70, 0));
        JComponent texts = new Column(0)
                .with(Labels.text(room.name(), Theme.STRONG, Theme.INK))
                .with(Labels.text(Texts.describe(room), Theme.BODY, Theme.MUTED))
                .component();
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setBackground(Theme.PAPER);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.RULE),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        row.add(code, BorderLayout.WEST);
        row.add(texts, BorderLayout.CENTER);
        row.add(action.component(), BorderLayout.EAST);
        row.setPreferredSize(new Dimension(300, row.getPreferredSize().height));
        return row;
    }

    private void join(Room room) {
        Background.run(() -> useCases.joinRoom().execute(new JoinRoomInput(room.code(), player)),
                joined -> navigator.showRoom(joined.code()), this::fail);
    }

    private void fail(RuntimeException error) {
        Labels.showError(notice, error.getMessage());
    }
}
