package org.flamingpie.concurrency;

import java.util.LinkedList;
import java.util.Queue;

public class BlockingQueue<T> {

    private final Queue<T> queue = new LinkedList<>();

    public synchronized void enqueue(T item) {
        queue.add(item);
        System.out.println("Enqueue = " + item);
        notify();
    }

    public synchronized T dequeue() {
        while (size() == 0) {
            try {
                System.out.println("Empty, wait");
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        T dequeued = queue.poll();
        System.out.println("Dequeue = " + dequeued);
        return dequeued;
    }

    /*
     * Так как работа со списком уже синхронизирована, то отдельно вести счетчик нет необходимости
     */
    public synchronized int size() {
        return queue.size();
    }
}
