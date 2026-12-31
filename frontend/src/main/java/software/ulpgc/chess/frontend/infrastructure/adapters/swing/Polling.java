package software.ulpgc.chess.frontend.infrastructure.adapters.swing;

import javax.swing.Timer;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class Polling<T> {
    private final Supplier<T> query;
    private final Consumer<T> onResult;
    private final Consumer<RuntimeException> onError;
    private final Timer timer;
    private boolean stopped = false;

    public Polling(int intervalMs, Supplier<T> query, Consumer<T> onResult, Consumer<RuntimeException> onError) {
        this.query = query;
        this.onResult = onResult;
        this.onError = onError;
        this.timer = new Timer(intervalMs, e -> tick());
        this.timer.setRepeats(false);
    }

    public void start() {
        tick();
    }

    public void stop() {
        stopped = true;
        timer.stop();
    }

    private void tick() {
        Background.run(query, result -> deliver(onResult, result), error -> deliver(onError, error));
    }

    private <V> void deliver(Consumer<V> consumer, V value) {
        if (stopped) return;
        consumer.accept(value);
        if (!stopped) timer.restart();
    }
}
