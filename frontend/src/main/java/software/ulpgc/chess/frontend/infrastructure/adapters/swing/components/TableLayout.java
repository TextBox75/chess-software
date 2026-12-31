package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;

public class TableLayout {
    public static final int SIDE_WIDTH = 380;

    public static JComponent of(JComponent board, JComponent side) {
        JPanel panel = new JPanel(new BorderLayout(36, 0));
        panel.setOpaque(false);
        side.setPreferredSize(new Dimension(SIDE_WIDTH, 0));
        panel.add(board, BorderLayout.CENTER);
        panel.add(side, BorderLayout.EAST);
        return panel;
    }
}
