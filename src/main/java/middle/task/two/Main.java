package middle.task.two;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        var options = Arrays.asList(args);
        Thread worker = new Thread(new DeamonTask(options.contains("--observe") ? 60 : 7), "NewThreadName");
        worker.setDaemon(options.contains("--daemon"));
        worker.start();
        System.out.println("PID: " + ProcessHandle.current().pid());
        Thread.sleep(4500);
        System.out.println("Main stopped");
    }
}
