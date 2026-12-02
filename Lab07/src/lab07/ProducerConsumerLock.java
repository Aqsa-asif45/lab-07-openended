package lab07;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Additional challenge: same Producer-Consumer, but using ReentrantLock + Condition
 * instead of synchronized / wait() / notify().
 *
 * Advantages: two separate conditions (notFull, notEmpty) so we only wake the
 * thread that actually needs it, and the lock can be fair / tried with timeout.
 */
public class ProducerConsumerLock {

    static class LockBuffer implements SharedBuffer {
        private final Queue<Integer> items = new LinkedList<>();
        private final int capacity;
        private final ReentrantLock lock = new ReentrantLock(true); // fair lock
        private final Condition notFull = lock.newCondition();
        private final Condition notEmpty = lock.newCondition();

        LockBuffer(int capacity) { this.capacity = capacity; }

        @Override
        public void put(int item) throws InterruptedException {
            lock.lock();                 // like entering a synchronized block
            try {
                while (items.size() == capacity) {
                    ThreadLogger.log("buffer FULL -> await()");
                    notFull.await();     // like wait()
                }
                items.add(item);
                ThreadLogger.log("produced " + item + "  buffer=" + items);
                notEmpty.signal();       // like notify(), but only wakes consumers
                ThreadLogger.log("signal() sent to consumer");
            } finally {
                lock.unlock();           // ALWAYS unlock in finally
            }
        }

        @Override
        public int take() throws InterruptedException {
            lock.lock();
            try {
                while (items.isEmpty()) {
                    ThreadLogger.log("buffer EMPTY -> await()");
                    notEmpty.await();
                }
                int item = items.poll();
                ThreadLogger.log("consumed " + item + "  buffer=" + items);
                notFull.signal();        // only wakes producers
                ThreadLogger.log("signal() sent to producer");
                return item;
            } finally {
                lock.unlock();
            }
        }
    }

    public static void run(int itemCount) throws InterruptedException {
        ThreadLogger.log("===== PART 3: Producer-Consumer with ReentrantLock =====");
        // REFACTORED: thread code is shared in SharedBuffer.runProducerConsumer()
        SharedBuffer.runProducerConsumer(new LockBuffer(3), itemCount, "LockProducer", "LockConsumer");
    }
}
