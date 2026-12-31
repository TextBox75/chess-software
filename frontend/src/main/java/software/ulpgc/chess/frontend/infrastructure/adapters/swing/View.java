package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import javax.swing.JComponent;

public interface View {
    JComponent component();

    default void dispose() { }
}
