import java.util.ArrayList;
import java.util.List;

public class MetricsCalculator {
    public static List<Process> cloneProcesses(List<Process> original) {
        List<Process> copy = new ArrayList<>();
        for (Process p : original) {
            copy.add(new Process(p));
        }
        return copy;
    }

    public static double calculateAverageTurnaroundTime(List<Process> processes) {
        if (processes == null || processes.isEmpty()) return 0.0;
        double totalTAT = 0.0;
        for (Process p : processes) {
            validateProcessTimestamps(p);
            totalTAT += p.getTurnaroundTime();
        }
        return totalTAT / processes.size();

    }


    public static double calculateAverageWaitingTime(List<Process> processes) {
        if (processes == null || processes.isEmpty()) return 0.0;
        double totalAWT = 0;
        for (Process p : processes) {
            validateProcessTimestamps(p);
            totalAWT += p.getWaitingTime();
        }
        return totalAWT / processes.size();

    }


    public static double calculateAverageResponseTime(List<Process> processes) {
        if (processes == null || processes.isEmpty()) return 0.0;
        double totalART = 0;
        for (Process p : processes) {
            validateProcessTimestamps(p);
            totalART += p.getResponseTime();
        }
        return totalART / processes.size();

    }


    public static void printMetricsTable(String schedulerName, List<Process> processes) {
        if (processes == null || processes.isEmpty()) {
            System.out.println("no processes to evaluate for " + schedulerName);
            return;
        }

        System.out.println("\n======================================================================");
        System.out.println("Performance Metrics - " + schedulerName);
        System.out.println("======================================================================");
        System.out.printf("%-8s %-8s %-8s %-8s %-8s %-8s %-8s %-8s%n", "Process", "Arrival", "Burst", "Start", "Finish", "TAT", "WT", "RT");
        System.out.println("----------------------------------------------------------------------");

        for (Process p : processes) {
            validateProcessTimestamps(p);
            System.out.printf("%-8s %-8d %-8d %-8d %-8d %-8d %-8d %-8d%n",
                    p.getId(),
                    p.getArrivalTime(),
                    p.getBurstTime(),
                    p.getFirstStartTime(),
                    p.getFinishTime(),
                    p.getTurnaroundTime(),
                    p.getWaitingTime(),
                    p.getResponseTime());
        }

        double avgWT = calculateAverageWaitingTime(processes);
        double avgTAT = calculateAverageTurnaroundTime(processes);
        double avgRT = calculateAverageResponseTime(processes);

        System.out.println("----------------------------------------------------------------------");
        System.out.printf("Average Waiting Time : %.2f%n", avgWT);
        System.out.printf("Average Turnaround Time : %.2f%n", avgTAT);
        System.out.printf("Average Response Time : %.2f%n", avgRT);
        System.out.println("======================================================================\n");

    }

    public static void printExperimentRow(int quantum, int cs, String schedulerName, List<Process> processes) {
        double awt = calculateAverageWaitingTime(processes);
        double atat = calculateAverageTurnaroundTime(processes);
        double art = calculateAverageResponseTime(processes);
        System.out.printf("Q=%-2d | CS=%-2d | %-15s | AWT: %-6.2f | ATAT: %-6.2f | ART: %-6.2f%n",
                quantum, cs, schedulerName, awt, atat, art);
    }


    public static void printSjfExperimentRow(int cs, List<Process> processes) {
        double awt = calculateAverageWaitingTime(processes);
        double atat = calculateAverageTurnaroundTime(processes);
        double art = calculateAverageResponseTime(processes);
        System.out.printf("Q=-- | CS=%-2d | %-15s | AWT: %-6.2f | ATAT: %-6.2f | ART: %-6.2f%n",
                cs, "Preemptive SJF", awt, atat, art);
    }

    private static void validateProcessTimestamps(Process p){
        if (p.getFirstStartTime() == -1 || p.getFinishTime() ==-1){
            throw new IllegalStateException(
                    "Process " + p.getId() + " is missing execution timestamps "
                            + "(firstStartTime=" + p.getFirstStartTime()
                            + ", finishTime=" + p.getFinishTime() + ")"
            );
        }
    }




}