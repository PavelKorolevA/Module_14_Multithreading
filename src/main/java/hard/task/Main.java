package hard.task;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Object monitor = new Object();
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch endTimedWait = new CountDownLatch(1);
        CountDownLatch endWait = new CountDownLatch(1);
        AtomicBoolean spinning = new AtomicBoolean(true);
        Thread worker = new Thread(() -> {
            started.countDown();
            while (spinning.get()) {
                Thread.onSpinWait();
            }
            try {
                endTimedWait.await(30, TimeUnit.SECONDS);
                endWait.await();
                synchronized (monitor) {
                    System.out.println("Поток вошёл в синхронизированный блок.");
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }, "StateWorker");

        boolean observe = args.length > 0 && args[0].equals("--observe");
        System.out.println("PID: " + ProcessHandle.current().pid());
        show(worker, Thread.State.NEW, observe);
        worker.start();
        try {
            if (!started.await(2, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Поток не стартовал.");
            }
            show(worker, Thread.State.RUNNABLE, observe);
            spinning.set(false);

            show(worker, Thread.State.TIMED_WAITING, observe);
            endTimedWait.countDown();
            show(worker, Thread.State.WAITING, observe);

            synchronized (monitor) {
                endWait.countDown();
                show(worker, Thread.State.BLOCKED, observe);
            }
        } finally {
            spinning.set(false);
            endTimedWait.countDown();
            endWait.countDown();
            worker.join();
        }
        show(worker, Thread.State.TERMINATED, false);
    }

    private static void show(Thread thread, Thread.State expected, boolean observe) throws InterruptedException {
        long start = System.nanoTime();
        long timeout = Duration.ofSeconds(2).toNanos();
        while (thread.getState() != expected) {
            if (System.nanoTime() - start >= timeout) {
                throw new IllegalStateException("Не получено состояние " + expected + ": " + thread.getState());
            }
            Thread.sleep(1);
        }
        System.out.printf("%s: %s%n", thread.getName(), thread.getState());
        if (observe) {
            Thread.sleep(3000);
        }
    }
}
