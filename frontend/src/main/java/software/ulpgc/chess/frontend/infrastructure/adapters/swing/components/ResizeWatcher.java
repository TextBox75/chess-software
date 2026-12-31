package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;

public record ResizeWatcher(Runnable onResize) implements ComponentListener {
    @Override
    public void componentResized(ComponentEvent e) {
        onResize.run();
    }

    @Override
    public void componentMoved(ComponentEvent e) { }

    @Override
    public void componentShown(ComponentEvent e) { }

    @Override
    public void componentHidden(ComponentEvent e) { }
}
