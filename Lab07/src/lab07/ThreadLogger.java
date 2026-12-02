package lab07;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Simple thread-safe logger.
 * Every thread action (start, wait, notify, stop ...) is printed on the console
 * AND appended to the file "thread_log.txt" in the project folder.
 */
public class ThreadLogger {

    private static final String LOG_FILE = "thread_log.txt";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    // Clears the old log file at the start of a new run
    public static synchronized void reset() {
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, false))) {
            out.println("===== Thread Log - Lab 07 =====");
        } catch (IOException e) {
            System.err.println("Could not reset log file: " + e.getMessage());
        }
    }

    // synchronized so two threads never write to the file at the same moment
    public static synchronized void log(String message) {
        String line = "[" + LocalTime.now().format(TIME) + "] ["
                + Thread.currentThread().getName() + "] " + message;
        System.out.println(line);
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            out.println(line);
        } catch (IOException e) {
            System.err.println("Could not write log: " + e.getMessage());
        }
    }
}
