package middle.task.two;

import java.util.concurrent.atomic.AtomicInteger;

public class DeamonTask implements Runnable {
    private static final AtomicInteger COUNT = new AtomicInteger();

    private final int steps;

    public DeamonTask(int steps) {
        this.steps = steps;
    }

    @Override
    public void run() {
        System.out.println("start");
        try {
            for (int step = 0; step < steps; step++) {
                Thread.sleep(1000);
                System.out.println(COUNT.incrementAndGet());
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
