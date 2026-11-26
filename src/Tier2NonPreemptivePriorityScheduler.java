import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class Tier2NonPreemptivePriorityScheduler {
    private PriorityQueue<Process> readyQueue;
    private final Comparator<Process> comparator;

    public Tier2NonPreemptivePriorityScheduler() {
        comparator = Comparator.comparingInt(Process::getEffectivePriority)
                .thenComparingInt(Process::getArrivalTime)
                .thenComparingInt(Process::getPid);
        readyQueue = new PriorityQueue<>(comparator);
    }

    public void addProcess(Process process) {
        readyQueue.add(process);
    }

    public Process selectNextProcess() {
        return readyQueue.poll();
    }

    public List<Process> getReadyQueue() {
        ArrayList<Process> arrayList = new ArrayList<>(readyQueue);
        arrayList.sort(comparator);
        return arrayList;
    }

    public boolean isEmpty() {
        return readyQueue.isEmpty();
    }

    public void reorderQueue() {
        ArrayList<Process> temp = new ArrayList<>();
        temp.addAll(readyQueue);
        readyQueue.clear();
        readyQueue.addAll(temp);
    }
}