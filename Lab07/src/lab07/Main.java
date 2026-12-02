package lab07;

/**
 * Lab 07 - Open Ended Lab
 * GitHub Integration, Code Optimization and Concurrency in Java.
 *
 * Run this class: Right click -> Run As -> Java Application.
 * Output is shown in the Console and also saved in thread_log.txt.
 */
public class Main {

<<<<<<< HEAD
    private static final int ITEMS = 10;
=======
    private static final int ITEMS = 8;
>>>>>>> branch 'main' of https://github.com/Aqsa-asif45/lab-07-openended.git

    public static void main(String[] args) throws InterruptedException {
        ThreadLogger.reset();

        ThreadLifecycleDemo.run();        // start, sleep, join, stop
        ProducerConsumer.run(ITEMS);      // synchronized + wait/notify
        ProducerConsumerLock.run(ITEMS);  // ReentrantLock + Condition

        ThreadLogger.log("===== ALL PARTS FINISHED - see thread_log.txt =====");
        ThreadLogger.close();             // write the buffered log to the file
    }
}
