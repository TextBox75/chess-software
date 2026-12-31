package software.ulpgc.chess.frontend.infrastructure.adapters.swing.components;

public class Messages {
    private static final int WIDTH = 600;

    public static Column of(String title, String text) {
        return new Column(16)
                .with(Labels.wrapped(title, Theme.TITLE, Theme.INK, WIDTH))
                .with(Labels.wrapped(text, Theme.BODY, Theme.INK, WIDTH));
    }
}
