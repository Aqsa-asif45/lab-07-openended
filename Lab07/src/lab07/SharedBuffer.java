package lab07;

/**
 * REFACTORING (new file):
 *   Before: ProducerConsumer and ProducerConsumerLock each had their OWN copy of
 *           the producer thread and consumer thread code (the same ~30 lines twice).
 *   After : both buffers implement this interface, and the producer/consumer
 *           threads are written ONCE in runProducerConsumer(), which works with
 *           any SharedBuffer (synchronized version OR ReentrantLock version).
 */
public interface SharedBuffer {

    void put(int item) throws InterruptedException;

    int take() throws InterruptedException;

    /** Starts one Producer and one Consumer thread on the given buffer and waits for both. */
    static void runProducerConsumer(SharedBuffer buffer, int itemCount,
                                    String producerName, String consumerName)
            throws InterruptedException {

        Thread producer = new Thread(() -> {
            ThreadLogger.log("STARTED");
            try {
                for (int i = 1; i <= itemCount; i++) {
                    buffer.put(i);
                    Thread.sleep(100); // producer is faster
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            ThreadLogger.log("STOPPED");
        }, producerName);

        Thread consumer = new Thread(() -> {
            ThreadLogger.log("STARTED");
            try {
                for (int i = 1; i <= itemCount; i++) {
                    buffer.take();
                    Thread.sleep(300); // consumer is slower -> buffer fills up
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            ThreadLogger.log("STOPPED");
        }, consumerName);

        producer.start();
        consumer.start();
        // join(): main thread waits until both threads have finished
        producer.join();
        consumer.join();
    }
}
