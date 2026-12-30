package dpanhan.desktop.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingWorker;
import org.junit.jupiter.api.Test;

class SwingWorkerCompletionTest {
    @Test
    void completionForwardsTheResultOrExecutionFailure() throws Exception {
        SwingWorker<String, Void> successfulWorker = new SwingWorker<>() {
            @Override
            protected String doInBackground() {
                return "completed";
            }
        };
        successfulWorker.execute();
        assertEquals("completed", successfulWorker.get());

        AtomicReference<String> result = new AtomicReference<>();
        SwingWorkerCompletion.handle(successfulWorker, result::set,
                exception -> { throw new AssertionError(exception); },
                exception -> { throw new AssertionError(exception); });
        assertEquals("completed", result.get());

        IllegalStateException cause = new IllegalStateException("failed");
        SwingWorker<String, Void> failedWorker = new SwingWorker<>() {
            @Override
            protected String doInBackground() {
                throw cause;
            }
        };
        failedWorker.execute();
        ExecutionException expected = org.junit.jupiter.api.Assertions.assertThrows(
                ExecutionException.class, failedWorker::get);

        AtomicReference<ExecutionException> failure = new AtomicReference<>();
        SwingWorkerCompletion.handle(failedWorker,
                resultValue -> { throw new AssertionError(resultValue); },
                exception -> { throw new AssertionError(exception); },
                failure::set);
        assertSame(expected.getCause(), failure.get().getCause());
    }

    @Test
    void interruptedCompletionRestoresTheInterruptFlagBeforeNotifying() throws Exception {
        CountDownLatch workStarted = new CountDownLatch(1);
        CountDownLatch finishWork = new CountDownLatch(1);
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                workStarted.countDown();
                finishWork.await();
                return "completed";
            }
        };
        worker.execute();
        assertTrue(workStarted.await(5, TimeUnit.SECONDS));

        CountDownLatch interruptionHandled = new CountDownLatch(1);
        AtomicBoolean interruptRestored = new AtomicBoolean();
        Thread completionThread = new Thread(() -> SwingWorkerCompletion.handle(worker,
                result -> { throw new AssertionError(result); },
                exception -> {
                    interruptRestored.set(Thread.currentThread().isInterrupted());
                    interruptionHandled.countDown();
                },
                exception -> { throw new AssertionError(exception); }));
        completionThread.start();
        completionThread.interrupt();

        try {
            assertTrue(interruptionHandled.await(5, TimeUnit.SECONDS));
            assertTrue(interruptRestored.get());
            completionThread.join(5000);
            assertFalse(completionThread.isAlive());
        } finally {
            finishWork.countDown();
        }
        worker.get();
    }
}
