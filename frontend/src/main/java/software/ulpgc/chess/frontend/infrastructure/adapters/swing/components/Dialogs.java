package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import software.ulpgc.chess.frontend.architecture.model.Piece;
import software.ulpgc.chess.frontend.architecture.model.PieceType;
import software.ulpgc.chess.frontend.architecture.model.Side;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.Texts;

import javax.swing.Icon;
import javax.swing.JOptionPane;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Optional;
import java.util.stream.Stream;

public class Dialogs {
    public static Optional<Piece> askPromotion(Component parent, Side side) {
        Piece[] pieces = Stream.of(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)
                .map(type -> new Piece(type, side))
                .toArray(Piece[]::new);
        String[] names = Stream.of(pieces).map(Texts::nameOf).toArray(String[]::new);
        int option = JOptionPane.showOptionDialog(parent, "¿En qué pieza se convierte tu peón?", "Coronación",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, new PieceIcon(new Piece(PieceType.PAWN, side)), names, names[0]);
        return option < 0 ? Optional.empty() : Optional.of(pieces[option]);
    }

    public static boolean confirmResign(Component parent) {
        String[] options = {"Rendirme", "Seguir jugando"};
        return JOptionPane.showOptionDialog(parent, "¿Dar la partida por perdida?", "Rendirse",
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]) == 0;
    }

    private record PieceIcon(Piece piece) implements Icon {
        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            PiecePainter.paint(g, piece, x + getIconWidth() / 2.0, y + getIconHeight() / 2.0, getIconWidth());
            g.dispose();
        }

        @Override
        public int getIconWidth() {
            return 56;
        }

        @Override
        public int getIconHeight() {
            return 56;
        }
    }
}
