package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import software.ulpgc.chess.frontend.architecture.model.Piece;
import software.ulpgc.chess.frontend.architecture.model.Side;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;

public class PiecePainter {
    private static final Color BLACK_PIECE = new Color(0x14201C);

    public static void paint(Graphics2D g, Piece piece, double x, double y, double squareSize) {
        GlyphVector glyph = Theme.PIECES.createGlyphVector(g.getFontRenderContext(), symbolOf(piece));
        Shape outline = glyph.getOutline();
        Rectangle2D king = Theme.PIECES.createGlyphVector(g.getFontRenderContext(), "♚").getOutline().getBounds2D();
        double scale = squareSize * .74 / king.getHeight();
        Rectangle2D bounds = outline.getBounds2D();

        AffineTransform placement = new AffineTransform();
        placement.translate(x, y + squareSize * .37);
        placement.scale(scale, scale);
        placement.translate(-bounds.getCenterX(), -king.getMaxY());
        Shape shape = placement.createTransformedShape(outline);

        boolean white = piece.side() == Side.WHITE;
        g.setColor(BLACK_PIECE);
        g.setStroke(new BasicStroke((float) squareSize * (white ? .05f : .02f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(shape);
        g.setColor(white ? Color.WHITE : BLACK_PIECE);
        g.fill(shape);
    }

    private static String symbolOf(Piece piece) {
        return switch (piece.type()) {
            case KING -> "♚";
            case QUEEN -> "♛";
            case ROOK -> "♜";
            case BISHOP -> "♝";
            case KNIGHT -> "♞";
            case PAWN -> "♟";
        };
    }
}
