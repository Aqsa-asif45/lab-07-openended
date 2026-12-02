package lab07;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Task 4: Inter-thread communication using synchronized + wait() / notify().
 * Producer puts items into a shared buffer, Consumer takes them out.
 */
public class ProducerConsumer {

    /** Shared resource: a buffer with a fixed capacity. */
    static class Buffer implements SharedBuffer {
        private final Queue<Integer> items = new LinkedList<>();
        private final int capacity;

        Buffer(int capacity) { this.capacity = capacity; }

        // synchronized: only one thread at a time can run put() or take() on this buffer
        @Override
        public synchronized void put(int item) throws InterruptedException {
            while (items.size() == capacity) {
                ThreadLogger.log("buffer FULL -> wait()");
                wait();   // releases the lock and sleeps until notified
            }
            items.add(item);
            ThreadLogger.log("produced " + item + "  buffer=" + items);
            notifyAll(); // wake up the consumer (buffer is not empty any more)
            ThreadLogger.log("notifyAll() sent");
        }

        @Override
        public synchronized int take() throws InterruptedException {
            while (items.isEmpty()) {
                ThreadLogger.log("buffer EMPTY -> wait()");
                wait();
            }
            int item = items.poll();
            ThreadLogger.log("consumed " + item + "  buffer=" + items);
            notifyAll(); // wake up the producer (there is space now)
            ThreadLogger.log("notifyAll() sent");
            return item;
        }
    }

    public static void run(int itemCount) throws InterruptedException {
        ThreadLogger.log("===== PART 2: Producer-Consumer with synchronized/wait/notify =====");
        // REFACTORED: thread code is shared in SharedBuffer.runProducerConsumer()
        SharedBuffer.runProducerConsumer(new Buffer(3), itemCount, "Producer", "Consumer");
    }
}
