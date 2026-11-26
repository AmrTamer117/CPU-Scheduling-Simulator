public class AgingScheduler {

    private final int agingInterval;

    public AgingScheduler(int agingInterval) {
        if (agingInterval <= 0) {
            throw new IllegalArgumentException("Aging interval must be positive");
        }
        this.agingInterval = agingInterval;
    }

    public void updatePriority(Process process) {
        int waitingTime = process.getTier2WaitTime();
        int aging = waitingTime / agingInterval;
        int newPriority = process.getInitialPriority() - aging;
        process.setEffectivePriority(newPriority);
    }

    public void updateWaitingProcesses(Tier2NonPreemptivePriorityScheduler tier2) {
        updateWaitingProcesses(tier2, null);
    }

    public void updateWaitingProcesses(Tier2NonPreemptivePriorityScheduler tier2, Process selectedWaiting) {

        for (Process process : tier2.getReadyQueue()) {
            process.incrementTier2WaitTime();
            updatePriority(process);
        }

        if (selectedWaiting != null) {
            selectedWaiting.incrementTier2WaitTime();
            updatePriority(selectedWaiting);
        }

        tier2.reorderQueue();
    }
}
