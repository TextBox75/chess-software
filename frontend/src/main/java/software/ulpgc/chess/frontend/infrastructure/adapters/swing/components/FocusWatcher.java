package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

public record FocusWatcher(Runnable onChange) implements FocusListener {
    @Override
    public void focusGained(FocusEvent e) {
        onChange.run();
    }

    @Override
    public void focusLost(FocusEvent e) {
        onChange.run();
    }
}
