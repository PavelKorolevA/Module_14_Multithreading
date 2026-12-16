package middle.task.three;

import java.lang.management.ManagementFactory;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(60_000);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }, "NewThreadName");
        worker.start();
        try {
            while (worker.getState() != Thread.State.TIMED_WAITING) {
                Thread.sleep(1);
            }
            System.out.println("PID: " + ProcessHandle.current().pid());
            for (var thread : ManagementFactory.getThreadMXBean().dumpAllThreads(false, false)) {
                System.out.println(thread.getThreadName() + ": " + thread.getThreadState());
            }
            if (args.length > 0 && args[0].equals("--observe")) {
                worker.join();
            }
        } finally {
            worker.interrupt();
            worker.join();
        }
    }
}
