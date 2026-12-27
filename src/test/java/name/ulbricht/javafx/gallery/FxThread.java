package name.ulbricht.javafx.gallery;

import javafx.application.Platform;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/// Runs test code on the JavaFX application thread. JavaFX runs on its headless platform (`test.jvm.options` in the
/// POM): no window opens and no display is needed.
final class FxThread {

    /// An action without a result that may throw any exception.
    @FunctionalInterface
    interface Action {

        /// Runs the action.
        ///
        /// @throws Exception if the action fails
        void run() throws Exception;
    }

    private static final long TIMEOUT_SECONDS = 60;
    private static final int COINIT_APARTMENTTHREADED = 2;

    /// Starts JavaFX once; every call gets its failure.
    private static final FutureTask<Void> START = new FutureTask<>(FxThread::start);
    private static final Queue<Throwable> UNCAUGHT = new ConcurrentLinkedQueue<>();

    private FxThread() {
    }

    /// Runs an action and waits for its result. The first call starts JavaFX.
    ///
    /// Also fails for exceptions of listeners and event handlers, which JavaFX only passes to the uncaught exception
    /// handler.
    ///
    /// @param <T> the type of the result
    /// @param action the action
    /// @return the result of the action
    /// @throws Exception if JavaFX does not start, or the action fails or does not end in time
    static <T> T call(final Callable<T> action) throws Exception {
        START.run();
        START.get();
        final var result = submit(action);
        // what the action posted with Platform.runLater
        submit(() -> null);
        final var uncaught = UNCAUGHT.poll();
        if (uncaught != null) {
            UNCAUGHT.clear();
            throw new AssertionError("Exception in a listener or event handler", uncaught);
        }
        return result;
    }

    /// Runs an action without a result and waits for its end, like [#call(Callable)].
    ///
    /// @param action the action
    /// @throws Exception if JavaFX does not start, or the action fails or does not end in time
    static void run(final Action action) throws Exception {
        call(() -> {
            action.run();
            return null;
        });
    }

    private static Void start() throws Exception {
        Platform.startup(() -> { });
        Platform.setImplicitExit(false);
        return submit(() -> {
            Thread.currentThread().setUncaughtExceptionHandler((_, e) -> UNCAUGHT.add(e));
            if (System.getProperty("os.name").startsWith("Windows")) {
                initializeCom();
            }
            return null;
        });
    }

    private static <T> T submit(final Callable<T> action) throws Exception {
        final var task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    }

    /// Initializes COM on the current thread. The Windows platform of JavaFX does this for the application thread, the
    /// headless one (JavaFX 27) does not; without it, disposing a media player crashes the JVM.
    @SuppressWarnings("restricted")
    private static void initializeCom() {
        final var initialize = Linker.nativeLinker().downcallHandle(
                SymbolLookup.libraryLookup("ole32", Arena.global()).findOrThrow("CoInitializeEx"),
                FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT));
        final int result;
        try {
            result = (int) initialize.invokeExact(MemorySegment.NULL, COINIT_APARTMENTTHREADED);
        } catch (final Throwable e) {
            throw new IllegalStateException("Cannot initialize COM", e);
        }
        if (result < 0) {
            throw new IllegalStateException("Cannot initialize COM: 0x" + Integer.toHexString(result));
        }
    }
}
