package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import javax.swing.JLabel;
import javax.swing.JTextArea;
import java.awt.Color;
import java.awt.Font;

public class Labels {
    public static JLabel text(String text, Font font, Color color) {
        JLabel label = new JLabel();
        label.putClientProperty("html.disable", true);
        label.setText(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JTextArea wrapped(String text, Font font, Color color, int width) {
        JTextArea area = new JTextArea(text);
        area.setFont(font);
        area.setForeground(color);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(null);
        area.setSize(width, Short.MAX_VALUE);
        return area;
    }

    public static JTextArea error(int width) {
        JTextArea area = wrapped("", Theme.BODY, Theme.RED, width);
        area.setVisible(false);
        return area;
    }

    public static void showError(JTextArea area, String message) {
        area.setText(message);
        area.setVisible(!message.isEmpty());
    }
}
