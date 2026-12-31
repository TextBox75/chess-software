package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Cursor;

public class FlatButton {
    private static final Color PLAIN_HOVER = new Color(0xEDF2F0);
    private static final Color DISABLED = new Color(0xC9D3CF);

    private final JButton button;
    private final Color background;
    private final Color hover;
    private final Color line;
    private final Color focusLine;

    private FlatButton(String text, Color background, Color foreground, Color hover, Color line, Color focusLine, Runnable action) {
        this.button = new JButton(text);
        this.background = background;
        this.hover = hover;
        this.line = line;
        this.focusLine = focusLine;
        button.setForeground(foreground);
        button.setFont(Theme.BODY);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> action.run());
        button.addChangeListener(e -> refresh());
        button.addFocusListener(new FocusWatcher(this::refresh));
        refresh();
    }

    public static FlatButton plain(String text, Runnable action) {
        return new FlatButton(text, Theme.PAPER, Theme.INK, PLAIN_HOVER, Theme.INK, Theme.PEN, action);
    }

    public static FlatButton primary(String text, Runnable action) {
        return new FlatButton(text, Theme.PEN, Color.WHITE, Theme.PEN.darker(), Theme.PEN, Theme.MARK, action);
    }

    public static FlatButton onDark(String text, Runnable action) {
        FlatButton flat = new FlatButton(text, Theme.INK, Color.WHITE, Theme.INK, Theme.INK, Theme.MARK, action);
        flat.button.setFont(Theme.SUBTITLE);
        return flat;
    }

    public JComponent component() {
        return button;
    }

    public void setText(String text) {
        button.setText(text);
    }

    public void setEnabled(boolean enabled) {
        button.setEnabled(enabled);
    }

    public boolean isEnabled() {
        return button.isEnabled();
    }

    private void refresh() {
        Color fill = currentBackground();
        button.setBackground(fill);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(button.isEnabled() ? line : DISABLED),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(button.isFocusOwner() ? focusLine : fill, 2),
                        BorderFactory.createEmptyBorder(5, 11, 5, 11))));
    }

    private Color currentBackground() {
        if (!button.isEnabled()) return DISABLED;
        return button.getModel().isRollover() ? hover : background;
    }
}
