package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import software.ulpgc.chess.frontend.infrastructure.adapters.swing.Background;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.util.function.Consumer;
import java.util.function.Function;

public class TextForm<T> {
    private final Column column = new Column(6);
    private final JTextField field = new JTextField();
    private final JTextArea error;
    private final FlatButton button;
    private final Function<String, T> action;
    private final Consumer<T> onSuccess;

    public TextForm(String label, String buttonText, int width, Function<String, T> action, Consumer<T> onSuccess) {
        this.action = action;
        this.onSuccess = onSuccess;
        this.error = Labels.error(width);
        this.button = FlatButton.primary(buttonText, this::submit);

        JLabel title = Labels.text(label, Theme.BODY, Theme.INK);
        title.setLabelFor(field);
        field.setFont(Theme.BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.INK),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        field.addActionListener(e -> submit());

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(field, BorderLayout.CENTER);
        row.add(button.component(), BorderLayout.EAST);
        column.with(title).with(row).with(error);
    }

    public JComponent component() {
        return column.component();
    }

    private void submit() {
        if (!button.isEnabled()) return;
        button.setEnabled(false);
        Labels.showError(error, "");
        String text = field.getText();
        Background.run(() -> action.apply(text), onSuccess, this::fail);
    }

    private void fail(RuntimeException failure) {
        button.setEnabled(true);
        Labels.showError(error, failure.getMessage());
        field.requestFocusInWindow();
    }
}
