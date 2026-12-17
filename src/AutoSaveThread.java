import java.io.IOException;

/**
 * AutoSaveThread.java
 * Demonstrates BOTH ways of creating threads in Java:
 *  1. Extending Thread (AutoSaveThread)
 *  2. Implementing Runnable (NotificationTask)
 * Also uses super(name), Thread.sleep(), and synchronized file saving.
 */
public class AutoSaveThread extends Thread {

    private final GatePass[] passes;
    private final int count;

    public AutoSaveThread(String threadName, GatePass[] passes, int count) {
        super(threadName); // Custom thread name
        this.passes = passes;
        this.count = count;
    }

    @Override
    public void run() {
        System.out.println("[" + getName() + "] Started (Priority: " + getPriority() + ").");
        try {
            Thread.sleep(400); // Simulate background preparation delay
            PassFileManager.savePasses(passes, count);
            System.out.println("[" + getName() + "] Auto-save completed successfully.");
        } catch (InterruptedException e) {
            System.out.println("[" + getName() + "] Thread interrupted: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("[" + getName() + "] I/O Error during auto-save: " + e.getMessage());
        }
    }
}

/**
 * NotificationTask demonstrates multithreading by implementing Runnable.
 */
class NotificationTask implements Runnable {

    private final GatePass[] passes;
    private final int count;

    public NotificationTask(GatePass[] passes, int count) {
        this.passes = passes;
        this.count = count;
    }

    @Override
    public void run() {
        Thread current = Thread.currentThread();
        System.out.println("[" + current.getName() + "] Started (Priority: " + current.getPriority() + ").");
        try {
            Thread.sleep(250);
            int pendingCount = 0;
            int outCount = 0;
            for (int i = 0; i < count; i++) {
                if (passes[i] != null) {
                    if (PassStatus.PENDING.equals(passes[i].getStatus())) {
                        pendingCount++;
                    } else if (PassStatus.CHECKED_OUT.equals(passes[i].getStatus())) {
                        outCount++;
                    }
                }
            }
            System.out.println("[" + current.getName() + "] Alert -> Pending approvals: "
                    + pendingCount + ", Currently checked out: " + outCount);
        } catch (InterruptedException e) {
            System.out.println("[" + current.getName() + "] Interrupted: " + e.getMessage());
        }
    }
}
