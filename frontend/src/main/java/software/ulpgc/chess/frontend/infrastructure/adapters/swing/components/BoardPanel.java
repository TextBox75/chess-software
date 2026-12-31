package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import software.ulpgc.chess.frontend.architecture.model.Move;
import software.ulpgc.chess.frontend.architecture.model.Piece;
import software.ulpgc.chess.frontend.architecture.model.Position;
import software.ulpgc.chess.frontend.architecture.model.Side;
import software.ulpgc.chess.frontend.architecture.model.Square;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.KeyStroke;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.Optional;
import java.util.function.Consumer;

public class BoardPanel {
    public record State(Position position, Optional<Move> lastMove, Optional<Square> checkedKing, Optional<Side> movableSide) {
        public static State still(Position position, Optional<Move> lastMove) {
            return new State(position, lastMove, Optional.empty(), Optional.empty());
        }
    }

    private static final int BORDER = 2;

    private final JLabel canvas = new JLabel(new Drawing(this::paint));
    private final Side orientation;
    private final Consumer<Move> onMove;
    private State state;
    private Square selected;
    private Square cursor;
    private Point dragPoint;
    private boolean wasSelected;

    public BoardPanel(Side orientation, State state, Consumer<Move> onMove) {
        this.orientation = orientation;
        this.state = state;
        this.onMove = onMove;
        this.cursor = orientation == Side.WHITE ? new Square(0, 0) : new Square(7, 7);
        canvas.getAccessibleContext().setAccessibleName("Tablero");
        BoardMouse mouse = new BoardMouse(this::press, this::drag, this::release, this::hover);
        canvas.addMouseListener(mouse);
        canvas.addMouseMotionListener(mouse);
    }

    public BoardPanel(State state) {
        this(Side.WHITE, state, move -> { });
    }

    public JComponent component() {
        return canvas;
    }

    public BoardPanel withKeyboard() {
        canvas.setFocusable(true);
        bind("UP", () -> moveCursor(0, 1));
        bind("DOWN", () -> moveCursor(0, -1));
        bind("LEFT", () -> moveCursor(-1, 0));
        bind("RIGHT", () -> moveCursor(1, 0));
        bind("SPACE", () -> choose(cursor));
        bind("ENTER", () -> choose(cursor));
        canvas.addFocusListener(new FocusWatcher(canvas::repaint));
        return this;
    }

    public void update(State state) {
        this.state = state;
        if (selected != null && !isMovable(selected)) {
            selected = null;
            dragPoint = null;
        }
        canvas.repaint();
    }

    private void choose(Square square) {
        if (isMovable(square)) {
            selected = square.equals(selected) ? null : square;
        } else {
            moveSelectedTo(square);
        }
        canvas.repaint();
    }

    private void moveSelectedTo(Square square) {
        if (selected == null || selected.equals(square)) return;
        Move move = new Move(selected, square);
        selected = null;
        onMove.accept(move);
    }

    private boolean isMovable(Square square) {
        return state.position().pieceAt(square)
                .filter(piece -> state.movableSide().filter(side -> side == piece.side()).isPresent())
                .isPresent();
    }

    private void press(Point point) {
        squareAt(point).ifPresent(square -> {
            if (canvas.isFocusable()) canvas.requestFocusInWindow();
            cursor = square;
            wasSelected = square.equals(selected);
            if (isMovable(square)) {
                selected = square;
            } else {
                moveSelectedTo(square);
            }
            canvas.repaint();
        });
    }

    private void drag(Point point) {
        if (selected == null || !selected.equals(cursor)) return;
        dragPoint = point;
        canvas.repaint();
    }

    private void release(Point point) {
        Optional<Square> target = squareAt(point);
        boolean dragged = dragPoint != null;
        dragPoint = null;
        if (dragged) {
            target.filter(square -> !isMovable(square)).ifPresent(this::moveSelectedTo);
        } else if (wasSelected && target.filter(square -> square.equals(selected)).isPresent()) {
            selected = null;
        }
        canvas.repaint();
    }

    private void hover(Point point) {
        boolean movable = squareAt(point).filter(this::isMovable).isPresent();
        canvas.setCursor(Cursor.getPredefinedCursor(movable ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    private void bind(String key, Runnable action) {
        canvas.registerKeyboardAction(e -> action.run(), KeyStroke.getKeyStroke(key), JComponent.WHEN_FOCUSED);
    }

    private void moveCursor(int right, int up) {
        int direction = orientation == Side.WHITE ? 1 : -1;
        cursor = new Square(
                Math.clamp(cursor.file() + right * direction, 0, 7),
                Math.clamp(cursor.rank() + up * direction, 0, 7));
        canvas.repaint();
    }

    private int squareSize() {
        return Math.max(1, (Math.min(canvas.getWidth(), canvas.getHeight()) - 2 * BORDER) / 8);
    }

    private Rectangle boundsOf(Square square) {
        int size = squareSize();
        int column = orientation == Side.WHITE ? square.file() : 7 - square.file();
        int row = orientation == Side.WHITE ? 7 - square.rank() : square.rank();
        return new Rectangle(BORDER + column * size, BORDER + row * size, size, size);
    }

    private Optional<Square> squareAt(Point point) {
        int size = squareSize();
        int column = Math.floorDiv(point.x - BORDER, size);
        int row = Math.floorDiv(point.y - BORDER, size);
        if (column < 0 || column > 7 || row < 0 || row > 7) return Optional.empty();
        return Optional.of(orientation == Side.WHITE ? new Square(column, 7 - row) : new Square(7 - column, row));
    }

    private void paint(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int size = squareSize();
        g.setColor(Theme.INK);
        g.fillRect(0, 0, size * 8 + 2 * BORDER, size * 8 + 2 * BORDER);
        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) paintSquare(g, new Square(file, rank));
        }
        state.position().pieces().forEach((square, piece) -> {
            if (dragPoint == null || !square.equals(selected)) paintPiece(g, piece, centerOf(square));
        });
        if (dragPoint != null && selected != null) {
            state.position().pieceAt(selected).ifPresent(piece -> paintPiece(g, piece, dragPoint));
        }
        g.dispose();
    }

    private void paintSquare(Graphics2D g, Square square) {
        Rectangle bounds = boundsOf(square);
        g.setColor(square.isDark() ? Theme.DARK_SQUARE : Theme.LIGHT_SQUARE);
        g.fill(bounds);
        if (square.equals(selected)) {
            highlight(g, bounds, .9f);
        } else if (state.lastMove().filter(move -> square.equals(move.from()) || square.equals(move.to())).isPresent()) {
            highlight(g, bounds, .5f);
        }
        if (state.checkedKing().filter(square::equals).isPresent()) frame(g, bounds, Theme.RED);
        if (canvas.isFocusOwner() && square.equals(cursor)) frame(g, bounds, Theme.PEN);
        paintCoordinates(g, square, bounds);
    }

    private void highlight(Graphics2D g, Rectangle bounds, float opacity) {
        var composite = g.getComposite();
        g.setComposite(AlphaComposite.SrcOver.derive(opacity));
        g.setColor(Theme.MARK);
        g.fill(bounds);
        g.setComposite(composite);
    }

    private void frame(Graphics2D g, Rectangle bounds, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(4));
        g.drawRect(bounds.x + 2, bounds.y + 2, bounds.width - 4, bounds.height - 4);
    }

    private void paintCoordinates(Graphics2D g, Square square, Rectangle bounds) {
        g.setFont(Theme.BODY.deriveFont(Math.max(10f, bounds.width * .17f)));
        g.setColor(square.isDark() ? Color.WHITE : Theme.INK);
        if (bounds.x == BORDER) {
            g.drawString(square.toString().substring(1), bounds.x + 4, bounds.y + g.getFontMetrics().getAscent());
        }
        if (bounds.y == BORDER + 7 * bounds.height) {
            String file = square.toString().substring(0, 1);
            g.drawString(file, bounds.x + bounds.width - g.getFontMetrics().stringWidth(file) - 4, bounds.y + bounds.height - 4);
        }
    }

    private void paintPiece(Graphics2D g, Piece piece, Point center) {
        PiecePainter.paint(g, piece, center.x, center.y, squareSize());
    }

    private Point centerOf(Square square) {
        Rectangle bounds = boundsOf(square);
        return new Point((int) bounds.getCenterX(), (int) bounds.getCenterY());
    }

    private record Drawing(Consumer<Graphics> painter) implements Icon {
        private static final int PREFERRED_SIZE = 600;

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            painter.accept(graphics);
        }

        @Override
        public int getIconWidth() {
            return PREFERRED_SIZE;
        }

        @Override
        public int getIconHeight() {
            return PREFERRED_SIZE;
        }
    }
}
