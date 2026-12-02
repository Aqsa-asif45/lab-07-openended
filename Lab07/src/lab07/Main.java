package lab07;

/**
 * Lab 07 - Open Ended Lab
 * GitHub Integration, Code Optimization and Concurrency in Java.
 *
 * Run this class: Right click -> Run As -> Java Application.
 * Output is shown in the Console and also saved in thread_log.txt.
 */
public class Main {

    private static final int ITEMS = 10;

    public static void main(String[] args) throws InterruptedException {
        ThreadLogger.reset();

        ThreadLifecycleDemo.run();        
        ProducerConsumer.run(ITEMS);      
        ProducerConsumerLock.run(ITEMS);  

        ThreadLogger.log("===== ALL PARTS FINISHED - see thread_log.txt =====");
        ThreadLogger.close();
    }
}
