public class Process {
    private static int counter = 0;
    private final int pid;
    private final String id;
    private final int arrivalTime;
    private final int burstTime;
    private final int initialPriority;
    private int remainingTime;
    private int effectivePriority;
    private int tier2WaitTime = 0;
    private int firstStartTime = -1;
    private int finishTime = -1;

    public Process(int arrivalTime, int burstTime, int initialPriority) {
        if (arrivalTime < 0) {
            throw new IllegalArgumentException("Arrival time cannot be negative");
        }
        if (burstTime <= 0) {
            throw new IllegalArgumentException("Burst time must be positive");
        }
        this.pid = ++counter;
        this.id = "P" + this.pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
        this.initialPriority = initialPriority;
        this.effectivePriority = initialPriority;
    }

    public Process(Process other) {
        this.pid = other.pid;
        this.id = other.id;
        this.arrivalTime = other.arrivalTime;
        this.burstTime = other.burstTime;
        this.initialPriority = other.initialPriority;
        this.remainingTime = other.burstTime;
        this.effectivePriority = other.initialPriority;
        this.tier2WaitTime = 0;
        this.firstStartTime = -1;
        this.finishTime = -1;
    }

    public static void resetCounter() {
        counter = 0;
    }

    public void resetState() {
        this.remainingTime = this.burstTime;
        this.effectivePriority = this.initialPriority;
        this.tier2WaitTime = 0;
        this.firstStartTime = -1;
        this.finishTime = -1;
    }

    public int getTurnaroundTime() {
        return finishTime - arrivalTime;
    }

    public int getWaitingTime() {
        return getTurnaroundTime() - burstTime;
    }

    public int getResponseTime() {
        return firstStartTime - arrivalTime;
    }

    public int getPid() {
        return pid;
    }

    public String getId() {
        return id;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getInitialPriority() {
        return initialPriority;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public void setRemainingTime(int remainingTime) {
        this.remainingTime = remainingTime;
    }

    public int getEffectivePriority() {
        return effectivePriority;
    }

    public void setEffectivePriority(int effectivePriority) {
        this.effectivePriority = effectivePriority;
    }

    public int getTier2WaitTime() {
        return tier2WaitTime;
    }

    public void incrementTier2WaitTime() {
        this.tier2WaitTime++;
    }

    public void resetTier2WaitTime() {
        this.tier2WaitTime = 0;
    }

    public int getFirstStartTime() {
        return firstStartTime;
    }

    public void setFirstStartTime(int firstStartTime) {
        if (this.firstStartTime == -1) {
            this.firstStartTime = firstStartTime;
        }
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }
}