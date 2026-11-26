import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class SJFScheduler {

    private PriorityQueue<Process> readyQueue;

    public SJFScheduler() {
        readyQueue = new PriorityQueue<>(Comparator.comparingInt(Process::getRemainingTime)
                .thenComparingInt(Process::getArrivalTime)
                .thenComparingInt(Process::getPid));
    }

    public void addProcess(Process process) {
        readyQueue.add(process);
    }

    public Process selectNextProcess() {
        return readyQueue.peek();
    }

    public void removeProcess(Process process) {
        readyQueue.remove(process);
    }

    public void updateProcess(Process process) {
        readyQueue.remove(process);
        readyQueue.add(process);
    }

    public List<Process> getReadyQueue() {
        return new ArrayList<>(readyQueue);
    }

    public boolean isEmpty() {
        return readyQueue.isEmpty();
    }

    public void run(List<Process> processes, int cs, boolean printLogs) {
        if (processes == null) {
            throw new IllegalArgumentException("Process list cannot be null");
        }
        for (Process p : processes) {
            p.resetState();
        }

        readyQueue.clear();
        ContextSwitch contextSwitch = new ContextSwitch(cs);

        List<Process> pending = new ArrayList<>(processes);
        pending.sort(Comparator.comparingInt(Process::getArrivalTime)
                .thenComparingInt(Process::getPid));

        int time = 0;
        int completed = 0;
        int arrivalIndex = 0;
        int total = processes.size();

        while (completed < total) {
            while (arrivalIndex < total && pending.get(arrivalIndex).getArrivalTime() <= time) {
                addProcess(pending.get(arrivalIndex));
                arrivalIndex++;
            }

            Process bestCandidate = selectNextProcess();
            if (contextSwitch.isSwitchingToDifferentTarget(bestCandidate)) {
                contextSwitch.abortPendingSwitch();
            }

            if (contextSwitch.isSwitching()) {
                if (printLogs) {
                    System.out.println("Time " + time + " | CPU: CONTEXT SWITCH");
                }
                time++;
                continue;
            }

            Process current = selectNextProcess();
            if (current == null) {
                contextSwitch.resetLastProcess();
                if (printLogs) {
                    System.out.println("Time " + time + " | CPU: IDLE");
                }
                time++;
                continue;
            }

            if (contextSwitch.shouldSwitch(current)) {
                if (printLogs) {
                    System.out.println("Time " + time + " | CPU: CONTEXT SWITCH");
                }
                time++;
                continue;
            }

            if (printLogs) {
                System.out.println("Time " + time + " | CPU: " + current.getId()
                        + " (Remaining: " + current.getRemainingTime() + ")");
            }

            contextSwitch.markRunning(current);
            current.setFirstStartTime(time);
            current.setRemainingTime(current.getRemainingTime() - 1);
            time++;

            if (current.getRemainingTime() == 0) {
                current.setFinishTime(time);
                removeProcess(current);
                completed++;
            } else {
                updateProcess(current);
            }
        }

        if (printLogs) {
            System.out.println("Time " + time + " | All processes completed.");
        }
    }
}