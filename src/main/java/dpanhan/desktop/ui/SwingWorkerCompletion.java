package dpanhan.desktop.ui;

import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

final class SwingWorkerCompletion {
    private SwingWorkerCompletion() {
    }

    static <T> void handle(
            SwingWorker<T, ?> worker,
            Consumer<? super T> onSuccess,
            Consumer<? super InterruptedException> onInterrupted,
            Consumer<? super ExecutionException> onFailure) {
        try {
            onSuccess.accept(worker.get());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            onInterrupted.accept(exception);
        } catch (ExecutionException exception) {
            onFailure.accept(exception);
        }
    }
}
