package lab07;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Simple thread-safe logger.
 * Every thread action (start, wait, notify, stop ...) is printed on the console
 * AND written to the file "thread_log.txt" in the project folder.
 *
 * OPTIMIZATION (refactored version):
 *   Before: the log file was opened and closed again for EVERY single line,
 *           which is slow (one disk open/close per message).
 *   After : the file is opened ONCE in reset() and kept open through a
 *           BufferedWriter, and closed once in close() at the end of the program.
 */
public class ThreadLogger {

    private static final String LOG_FILE = "thread_log.txt";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    // one shared writer for the whole program (opened once)
    private static PrintWriter out;

    // Opens the log file once and clears the old content
    public static synchronized void reset() {
        close();
        try {
            out = new PrintWriter(new BufferedWriter(new FileWriter(LOG_FILE, false)));
            out.println("===== Thread Log - Lab 07 =====");
        } catch (IOException e) {
            System.err.println("Could not open log file: " + e.getMessage());
        }
    }

    // synchronized so two threads never write to the file at the same moment
    public static synchronized void log(String message) {
        String line = "[" + LocalTime.now().format(TIME) + "] ["
                + Thread.currentThread().getName() + "] " + message;
        System.out.println(line);
        if (out != null) {
            out.println(line); // goes into the buffer, no file open/close needed
        }
    }

    // Writes everything left in the buffer to the file and closes it
    public static synchronized void close() {
        if (out != null) {
            out.close();
            out = null;
        }
    }
}
