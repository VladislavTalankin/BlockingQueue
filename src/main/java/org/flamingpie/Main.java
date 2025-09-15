package org.flamingpie;

import org.flamingpie.concurrency.BlockingQueue;

import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) {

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
        executor.submit(consumer);

        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }

    }
}