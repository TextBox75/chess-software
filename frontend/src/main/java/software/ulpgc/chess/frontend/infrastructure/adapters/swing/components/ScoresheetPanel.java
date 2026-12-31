package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import software.ulpgc.chess.frontend.architecture.model.Move;
import software.ulpgc.chess.frontend.architecture.model.Notation;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.function.IntConsumer;

public class ScoresheetPanel {
    private List<Move> moves;
    private List<String> notation = List.of();
    private int current = -1;
    private final DefaultTableModel model;
    private final JTable table;
    private final JScrollPane scroll;

    public ScoresheetPanel(String white, String black) {
        model = new DefaultTableModel(new Object[]{"", white, black}, 0);
        table = new JTable(model);
        scroll = new JScrollPane(table);
        table.setRowHeight(32);
        table.setFont(Theme.BODY);
        table.setFocusable(false);
        table.setRowSelectionAllowed(false);
        table.setShowVerticalLines(false);
        table.setGridColor(Theme.RULE);
        table.setDefaultRenderer(Object.class, cells());
        table.setDefaultEditor(Object.class, null);
        table.getTableHeader().setDefaultRenderer(headers());
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.getColumnModel().getColumn(0).setMaxWidth(48);
        scroll.getViewport().setBackground(Theme.PAPER);
        scroll.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, Theme.INK));
        scroll.setPreferredSize(new Dimension(360, 160));
        scroll.setMinimumSize(new Dimension(200, 100));
        scroll.getViewport().addComponentListener(new ResizeWatcher(this::revealCurrent));
    }

    public JComponent component() {
        return scroll;
    }

    public ScoresheetPanel onSelect(IntConsumer listener) {
        table.addMouseListener(new PressWatcher(point -> {
            int move = moveAt(table.rowAtPoint(point), table.columnAtPoint(point));
            if (move > 0) listener.accept(move);
        }));
        return this;
    }

    public void update(List<Move> moves, int current) {
        if (moves.equals(this.moves) && current == this.current) return;
        if (!moves.equals(this.moves)) {
            this.moves = moves;
            this.notation = Notation.of(moves);
            writeRows();
        }
        this.current = current;
        revealCurrent();
        table.repaint();
    }

    private void writeRows() {
        model.setRowCount(0);
        for (int i = 0; i < notation.size(); i += 2) {
            String reply = i + 1 < notation.size() ? notation.get(i + 1) : "";
            model.addRow(new Object[]{i / 2 + 1, notation.get(i), reply});
        }
    }

    private void revealCurrent() {
        table.scrollRectToVisible(table.getCellRect(Math.max(0, (current - 1) / 2), 0, true));
    }

    private int moveAt(int row, int column) {
        int move = row * 2 + column;
        return row < 0 || column < 1 || move > notation.size() ? 0 : move;
    }

    private TableCellRenderer cells() {
        JLabel label = cell(Theme.BODY);
        return (table, value, selected, focused, row, column) -> {
            int move = moveAt(row, column);
            label.setText(String.valueOf(value));
            label.setForeground(column == 0 ? Theme.MUTED : Theme.PEN);
            label.setHorizontalAlignment(column == 0 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            label.setBackground(move > 0 && move == current ? Theme.CURRENT_MOVE : Theme.PAPER);
            return label;
        };
    }

    private TableCellRenderer headers() {
        JLabel label = cell(Theme.STRONG);
        label.setForeground(Theme.INK);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.RULE), label.getBorder()));
        return (table, value, selected, focused, row, column) -> {
            label.setText(String.valueOf(value));
            return label;
        };
    }

    private JLabel cell(Font font) {
        JLabel label = Labels.text("", font, Color.BLACK);
        label.setOpaque(true);
        label.setBackground(Theme.PAPER);
        label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        return label;
    }
}
