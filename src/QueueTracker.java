
import java.util.List;
import java.util.Queue;

public class QueueTracker {

    public void printState(
        int time,
        Process running,
        Queue<Process> tier1,
        List<Process> tier2,
        boolean switching) {

        System.out.println("--------------------");
        System.out.println("Time: " + time);

        if (switching) {
            System.out.println("CPU: CONTEXT SWITCH");
        } else if (running == null) {
            System.out.println("CPU: IDLE");
        } else {
            System.out.println("CPU: " + running.getId());
        }

        System.out.println("Tier 1:");

        if (tier1.isEmpty()) {
            System.out.println("  Empty");
        } else {
            for (Process p : tier1) {
                System.out.println(
                    "  " + p.getId() + " | Remaining: " + p.getRemainingTime()
                                     + " | Priority: " + p.getEffectivePriority()
                );
            }
        }

        System.out.println("Tier 2:");

        if (tier2.isEmpty()) {
            System.out.println("  Empty");
        } else {
            for (Process p : tier2) {
                System.out.println(
                    "  " + p.getId()
                    + " | Remaining: " + p.getRemainingTime()
                    + " | Priority: " + p.getEffectivePriority()
                );
            }
        }
    }

    public void printState(
            int time,
            Process running,
            Queue<Process> tier1,
            List<Process> tier2) {

        printState(time, running, tier1, tier2, false);
    }

}
