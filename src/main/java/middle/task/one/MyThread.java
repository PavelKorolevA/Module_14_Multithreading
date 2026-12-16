package middle.task.one;

public class MyThread extends Thread {
    @Override
    public void run() {
        Thread current = Thread.currentThread();
        System.out.println(current);
        System.out.printf("Имя: %s. Приоритет: %d. Группа: %s.%n",
                current.getName(), current.getPriority(), current.getThreadGroup().getName());
    }
}
