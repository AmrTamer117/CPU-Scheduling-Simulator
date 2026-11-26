import java.util.ArrayDeque;
import java.util.Queue;

public class Tier1RoundRobinScheduler {

    private Queue<Process> readyQueue;
    private int quantum;

    // Constructor
    public Tier1RoundRobinScheduler(int quantum){
        if (quantum <= 0) {
            throw new IllegalArgumentException("Quantum must be positive");
        }
        readyQueue = new ArrayDeque<>();
        this.quantum = quantum;
    }

    // Add process
    public void addProcess(Process process){
        readyQueue.add(process);
    }
    // Execute next process
    public Process executeNext() {
        if (readyQueue.isEmpty()) return null;

        Process process = readyQueue.poll();

        int remainingTime = process.getRemainingTime();
        int timeUsed = Math.min(quantum, remainingTime);

        remainingTime -= timeUsed;
        process.setRemainingTime(remainingTime);

        return process;
    }
    // Get ready queue
    public Queue<Process> getReadyQueue(){
        return new ArrayDeque<>(readyQueue);
    }

    // Check if empty
    public boolean isEmpty(){
        return readyQueue.isEmpty();
    }

    public Process selectNextProcess() {
        return readyQueue.poll();
    }

    public int getQuantum() {
        return quantum;
    }

}

