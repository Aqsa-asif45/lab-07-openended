package lab07;

/**
 * Task 3: Concurrency with multithreading.
 *
 * Three threads doing different jobs:
 *   - CalculationThread : computes the sum of squares 1..10
 *   - ReportThread      : must wait for the calculation (join) and then prints the result
 *   - DataLoggerThread  : keeps logging "heartbeat" data until we STOP it
 *
 * Shows the lifecycle states: NEW -> RUNNABLE -> TIMED_WAITING (sleep) -> TERMINATED
 */
public class ThreadLifecycleDemo {

    // shared result written by the calculation thread, read by the report thread
    private static long result = 0;

    /** Thread 1: does calculations. */
    static class CalculationThread extends Thread {
        CalculationThread() { super("Calculator"); }

        @Override
        public void run() {
            ThreadLogger.log("STARTED calculation");
            long sum = 0;
            for (int i = 1; i <= 10; i++) {
                sum += (long) i * i;
                try {
                    // sleep(): thread goes into TIMED_WAITING state for 100 ms
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    ThreadLogger.log("interrupted");
                    return;
                }
            }
            result = sum;
            ThreadLogger.log("FINISHED calculation, sum of squares = " + sum);
        }
    }

    /** Thread 2: depends on the Calculator thread. */
    static class ReportThread extends Thread {
        private final Thread dependsOn;

        ReportThread(Thread dependsOn) {
            super("Reporter");
            this.dependsOn = dependsOn;
        }

        @Override
        public void run() {
            ThreadLogger.log("STARTED, waiting for Calculator using join()");
            try {
                // join(): this thread WAITS here until the Calculator thread is TERMINATED
                dependsOn.join();
            } catch (InterruptedException e) {
                return;
            }
            ThreadLogger.log("Calculator done -> REPORT: result = " + result);
        }
    }

    /** Thread 3: logs data in a loop until it is stopped. */
    static class DataLoggerThread extends Thread {
        // volatile so the change made by main thread is visible to this thread immediately
        private volatile boolean running = true;

        DataLoggerThread() { super("DataLogger"); }

        /**
         * stop(): Thread.stop() is deprecated (unsafe - it can leave objects half-updated)
         * and throws UnsupportedOperationException in new Java versions.
         * The safe way is a flag + interrupt(), so the thread finishes cleanly by itself.
         */
        public void stopLogging() {
            running = false;
            interrupt(); // wakes the thread up if it is sleeping
        }

        @Override
        public void run() {
            ThreadLogger.log("STARTED data logging");
            int count = 1;
            while (running) {
                ThreadLogger.log("logging data record #" + count++);
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    // interrupt() was called -> loop ends because running == false
                }
            }
            ThreadLogger.log("STOPPED data logging");
        }
    }

    public static void run() throws InterruptedException {
        ThreadLogger.log("===== PART 1: Thread lifecycle (start, sleep, join, stop) =====");

        CalculationThread calc = new CalculationThread();
        ReportThread report = new ReportThread(calc);
        DataLoggerThread logger = new DataLoggerThread();

        ThreadLogger.log("Calculator state before start: " + calc.getState()); // NEW

        // start(): creates a new thread and calls run() on it (state -> RUNNABLE)
        calc.start();
        report.start();
        logger.start();

        Thread.sleep(50);
        ThreadLogger.log("Calculator state while running: " + calc.getState()); // RUNNABLE / TIMED_WAITING

        // main thread waits for the calculator and reporter to finish
        calc.join();
        report.join();
        ThreadLogger.log("Calculator state after join: " + calc.getState()); // TERMINATED

        // stop the endless logger thread, then join so we know it really ended
        logger.stopLogging();
        logger.join();
        ThreadLogger.log("DataLogger state after stop: " + logger.getState()); // TERMINATED
    }
}
