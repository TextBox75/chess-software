package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import javax.swing.SwingUtilities;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class Background {
    public static <T> void run(Supplier<T> task, Consumer<T> onSuccess, Consumer<RuntimeException> onError) {
        Thread thread = new Thread(() -> {
            try {
                T result = task.get();
                SwingUtilities.invokeLater(() -> onSuccess.accept(result));
            } catch (RuntimeException e) {
                SwingUtilities.invokeLater(() -> onError.accept(e));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
}
