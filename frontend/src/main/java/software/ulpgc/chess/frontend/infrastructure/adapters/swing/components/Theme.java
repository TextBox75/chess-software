package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Set;
import java.util.stream.Stream;

public class Theme {
    public static final Color PAPER = Color.WHITE;
    public static final Color PAGE = new Color(0xDFE6E3);
    public static final Color INK = new Color(0x1D2B27);
    public static final Color MUTED = new Color(0x51625C);
    public static final Color RULE = new Color(0xB4C3BD);
    public static final Color PEN = new Color(0x1B3FA0);
    public static final Color RED = new Color(0xA8201A);
    public static final Color MARK = new Color(0xE9C84A);
    public static final Color CURRENT_MOVE = new Color(0xF6E9B2);
    public static final Color LIGHT_SQUARE = new Color(0xE6EBD9);
    public static final Color DARK_SQUARE = new Color(0x4F7A63);

    private static final Set<String> INSTALLED = Set.of(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());

    public static final Font BODY = new Font(firstInstalled("Segoe UI", "Helvetica Neue"), Font.PLAIN, 16);
    public static final Font STRONG = BODY.deriveFont(Font.BOLD);
    public static final Font SUBTITLE = STRONG.deriveFont(18f);
    public static final Font TITLE = STRONG.deriveFont(26f);
    public static final Font HERO = STRONG.deriveFont(32f);
    public static final Font CODE = STRONG.deriveFont(120f);
    public static final Font PIECES = new Font(
            firstInstalled("Segoe UI Symbol", "Apple Symbols", "DejaVu Sans"), Font.PLAIN, 64);

    private static String firstInstalled(String... families) {
        return Stream.of(families).filter(INSTALLED::contains).findFirst().orElse(Font.SANS_SERIF);
    }
}
