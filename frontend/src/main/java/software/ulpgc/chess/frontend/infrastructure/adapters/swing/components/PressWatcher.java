package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.function.Consumer;

public record PressWatcher(Consumer<Point> onPress) implements MouseListener {
    @Override
    public void mousePressed(MouseEvent e) {
        onPress.accept(e.getPoint());
    }

    @Override
    public void mouseClicked(MouseEvent e) { }

    @Override
    public void mouseReleased(MouseEvent e) { }

    @Override
    public void mouseEntered(MouseEvent e) { }

    @Override
    public void mouseExited(MouseEvent e) { }
}
