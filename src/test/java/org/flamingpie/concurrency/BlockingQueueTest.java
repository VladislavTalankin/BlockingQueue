package org.flamingpie.concurrency;

import org.junit.jupiter.api.Test;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class BlockingQueueTest {

    @Test
    void testEnqueueAndDequeueSingleThread() {
        BlockingQueue<Integer> queue = new BlockingQueue<>();
        queue.enqueue(1);
        queue.enqueue(2);

        assertEquals(2, queue.size());
        assertEquals(1, queue.dequeue());
        assertEquals(2, queue.dequeue());
        assertEquals(0, queue.size());
    }

    @Test
    void testBlockingDequeue() throws InterruptedException, ExecutionException, TimeoutException {
        BlockingQueue<Integer> queue = new BlockingQueue<>();
        ExecutorService executor = Executors.newSingleThreadExecutor();

        Future<Integer> future = executor.submit(queue::dequeue);

        Thread.sleep(200);

        assertFalse(future.isDone());

        queue.enqueue(42);

        assertEquals(42, future.get(1, TimeUnit.SECONDS));

        executor.shutdownNow();
    }

    @Test
    void testMultipleProducersAndConsumers() throws InterruptedException, ExecutionException, TimeoutException {
        BlockingQueue<Integer> queue = new BlockingQueue<>();
        ExecutorService executor = Executors.newFixedThreadPool(4);

        Runnable producer = () -> {
            for (int i = 0; i < 10; i++) {
                queue.enqueue(i);
            }
        };

        Callable<Integer> consumer = () -> {
            int sum = 0;
            for (int i = 0; i < 10; i++) {
                sum += queue.dequeue();
            }
            return sum;
        };

        executor.submit(producer);
        Future<Integer> consumerResult = executor.submit(consumer);

        int result = consumerResult.get(2, TimeUnit.SECONDS);

        // сумма чисел 0..9 = 45
        assertEquals(45, result);

        executor.shutdownNow();
    }
}