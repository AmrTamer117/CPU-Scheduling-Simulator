import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ACSScheduler {

    public void run(List<Process> processes, int quantum, int cs, int agingInterval, boolean printLogs){
        Tier1RoundRobinScheduler tier1 = new Tier1RoundRobinScheduler(quantum);
        Tier2NonPreemptivePriorityScheduler tier2 = new Tier2NonPreemptivePriorityScheduler();
        AgingScheduler agingScheduler = new AgingScheduler(agingInterval);
        ContextSwitch contextSwitch = new ContextSwitch(cs);
        QueueTracker queueTracker = new QueueTracker();

        List<Process> pending = new ArrayList<>(processes);
        pending.sort(Comparator.comparingInt(Process::getArrivalTime).thenComparing(Process::getId));

        int time = 0;
        int completed = 0;
        int arrivalIndex = 0;
        int total = processes.size();

        Process currentProcess = null;
        boolean runningFromTier1 = false;
        int quantumUsed =0;

        while (completed < total){
            while (arrivalIndex < total && pending.get(arrivalIndex).getArrivalTime() <= time) {
                tier1.addProcess(pending.get(arrivalIndex));
                arrivalIndex++;
            }

            if (contextSwitch.isSwitching()) {
                if (printLogs) {
                    queueTracker.printState(time, null, tier1.getReadyQueue(), tier2.getReadyQueue(), true);
                }
                agingScheduler.updateWaitingProcesses(tier2);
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
                    queueTracker.printState(time, null, tier1.getReadyQueue(), tier2.getReadyQueue(), false);
                }
                time++;
                continue;
            }

            if (contextSwitch.shouldSwitch(currentProcess)) {
                if (printLogs) {
                    queueTracker.printState(time, null, tier1.getReadyQueue(), tier2.getReadyQueue(), true);
                }
                agingScheduler.updateWaitingProcesses(tier2);
                time++;
                continue;
            }

            if (printLogs) {
                queueTracker.printState(time, currentProcess, tier1.getReadyQueue(), tier2.getReadyQueue(), false);
            }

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
            queueTracker.printState(time, null, tier1.getReadyQueue(), tier2.getReadyQueue(), false);
        }
    }
}