package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class Column {
    private final JPanel panel = new JPanel(new GridBagLayout());
    private final int gap;

    public Column(int gap) {
        this.gap = gap;
        panel.setOpaque(false);
    }

    public JComponent component() {
        return panel;
    }

    public Column with(JComponent component) {
        return add(component, GridBagConstraints.HORIZONTAL, 0);
    }

    public Column withNatural(JComponent component) {
        return add(component, GridBagConstraints.NONE, 0);
    }

    public Column filledBy(JComponent component) {
        return add(component, GridBagConstraints.BOTH, 1);
    }

    public Column alignedTop() {
        JPanel rest = new JPanel();
        rest.setOpaque(false);
        return filledBy(rest);
    }

    private Column add(JComponent component, int fill, double weightY) {
        int row = panel.getComponentCount();
        panel.add(component, new GridBagConstraints(0, row, 1, 1, 1, weightY,
                GridBagConstraints.NORTHWEST, fill, new Insets(row == 0 ? 0 : gap, 0, 0, 0), 0, 0));
        return this;
    }
}
