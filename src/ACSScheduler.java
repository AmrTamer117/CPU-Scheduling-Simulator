import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ACSScheduler {

    public void run(List<Process> processes, int quantum, int cs,
                    int agingInterval, boolean printLogs) {
        if (processes == null) {
            throw new IllegalArgumentException("Process list cannot be null");
        }
        for (Process p : processes) {
            p.resetState();
        }

        Tier1RoundRobinScheduler tier1 = new Tier1RoundRobinScheduler(quantum);
        Tier2NonPreemptivePriorityScheduler tier2 = new Tier2NonPreemptivePriorityScheduler();
        AgingScheduler agingScheduler = new AgingScheduler(agingInterval);
        ContextSwitch contextSwitch = new ContextSwitch(cs);
        QueueTracker queueTracker = new QueueTracker();

        List<Process> pending = new ArrayList<>(processes);
        pending.sort(Comparator.comparingInt(Process::getArrivalTime)
                .thenComparingInt(Process::getPid));

        int time = 0;
        int completed = 0;
        int arrivalIndex = 0;
        int total = processes.size();

        Process currentProcess = null;
        boolean runningFromTier1 = false;
        int quantumUsed = 0;

        while (completed < total) {
            while (arrivalIndex < total && pending.get(arrivalIndex).getArrivalTime() <= time) {
                tier1.addProcess(pending.get(arrivalIndex));
                arrivalIndex++;
            }

            // A Tier 2 process selected for dispatch has not started running yet.
            // If Tier 1 work arrives before its context switch finishes, abort the
            // pending switch, return it to Tier 2, and dispatch Tier 1 first.
            if (currentProcess != null && !runningFromTier1
                    && contextSwitch.hasPendingSwitch() && !tier1.isEmpty()) {
                tier2.addProcess(currentProcess);
                currentProcess = null;
                quantumUsed = 0;
                contextSwitch.abortPendingSwitch();
            }

            if (contextSwitch.isSwitching()) {
                if (printLogs) {
                    queueTracker.printState(time, null, tier1.getReadyQueue(),
                            tier2.getReadyQueue(), true);
                }
                agingScheduler.updateWaitingProcesses(tier2,
                        currentProcess != null && !runningFromTier1 ? currentProcess : null);
                time++;
                continue;
            }

            if (currentProcess == null) {
                if (!tier1.isEmpty()) {
                    currentProcess = tier1.selectNextProcess();
                    runningFromTier1 = true;
                    quantumUsed = 0;
                } else if (!tier2.isEmpty()) {
                    currentProcess = tier2.selectNextProcess();
                    runningFromTier1 = false;
                    quantumUsed = 0;
                }
            }

            if (currentProcess == null) {
                contextSwitch.resetLastProcess();
                if (printLogs) {
                    queueTracker.printState(time, null, tier1.getReadyQueue(),
                            tier2.getReadyQueue(), false);
                }
                time++;
                continue;
            }

            if (contextSwitch.shouldSwitch(currentProcess)) {
                if (printLogs) {
                    queueTracker.printState(time, null, tier1.getReadyQueue(),
                            tier2.getReadyQueue(), true);
                }
                agingScheduler.updateWaitingProcesses(tier2,
                        !runningFromTier1 ? currentProcess : null);
                time++;
                continue;
            }

            if (printLogs) {
                queueTracker.printState(time, currentProcess, tier1.getReadyQueue(),
                        tier2.getReadyQueue(), false);
            }

            contextSwitch.markRunning(currentProcess);
            currentProcess.setFirstStartTime(time);
            currentProcess.setRemainingTime(currentProcess.getRemainingTime() - 1);
            if (runningFromTier1) {
                quantumUsed++;
            }

            agingScheduler.updateWaitingProcesses(tier2);
            time++;

            if (currentProcess.getRemainingTime() == 0) {
                currentProcess.setFinishTime(time);
                completed++;
                currentProcess = null;
                runningFromTier1 = false;
                quantumUsed = 0;
            } else if (runningFromTier1 && quantumUsed == tier1.getQuantum()) {
                currentProcess.resetTier2WaitTime();
                tier2.addProcess(currentProcess);
                currentProcess = null;
                runningFromTier1 = false;
                quantumUsed = 0;
            }
        }

        if (printLogs) {
            queueTracker.printState(time, null, tier1.getReadyQueue(),
                    tier2.getReadyQueue(), false);
        }
    }
}