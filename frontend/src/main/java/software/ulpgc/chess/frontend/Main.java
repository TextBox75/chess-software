package software.ulpgc.chess.frontend;

import software.ulpgc.chess.frontend.architecture.ports.ChessService;
import software.ulpgc.chess.frontend.architecture.usecase.UseCases;
import software.ulpgc.chess.frontend.infrastructure.adapters.http.HttpChessService;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {
    private static final String DEFAULT_BACKEND = "http://localhost:7070";

    public static void main(String[] args) {
        ChessService service = new HttpChessService(System.getProperty("backend.url", DEFAULT_BACKEND));
        UseCases useCases = UseCases.with(service);
        SwingUtilities.invokeLater(() -> {
            useSystemLookAndFeel();
            new MainFrame(useCases).open();
        });
    }

    private static void useSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            System.err.println("No se puede usar el aspecto del sistema: " + e.getMessage());
        }
    }
}
