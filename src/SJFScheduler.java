import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class SJFScheduler {

    private PriorityQueue<Process> readyQueue;
    public SJFScheduler() {
        readyQueue = new PriorityQueue<>(Comparator.comparingInt(Process::getRemainingTime)
                .thenComparingInt(Process::getArrivalTime).thenComparing(Process::getId));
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
}