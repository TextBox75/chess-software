package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import javax.swing.event.MouseInputListener;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public record BoardMouse(
        Consumer<Point> onPress,
        Consumer<Point> onDrag,
        Consumer<Point> onRelease,
        Consumer<Point> onHover
) implements MouseInputListener {
    @Override
    public void mousePressed(MouseEvent e) {
        onPress.accept(e.getPoint());
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        onDrag.accept(e.getPoint());
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        onRelease.accept(e.getPoint());
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        onHover.accept(e.getPoint());
    }

    @Override
    public void mouseClicked(MouseEvent e) { }

    @Override
    public void mouseEntered(MouseEvent e) { }

    @Override
    public void mouseExited(MouseEvent e) { }
}
