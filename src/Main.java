import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        int agingInterval = 4;

        SJFScheduler sjf = new SJFScheduler();
        ACSScheduler acs = new ACSScheduler();

        List<Process> tc1 = createTestCase1();
        List<Process> tc2 = createTestCase2();
        List<Process> tc3 = createTestCase3();

        runDetailedTestCase("TEST CASE 1 (Q=3, CS=0)", tc1, 3, 0, agingInterval, sjf, acs);
        runDetailedTestCase("TEST CASE 2 (Q=3, CS=1)", tc2, 3, 1, agingInterval, sjf, acs);
        runDetailedTestCase("TEST CASE 3 - CUSTOM (Q=3, CS=1)", tc3, 3, 1, agingInterval, sjf, acs);

        runExperiments("TEST CASE 1", tc1, agingInterval, sjf, acs);
        runExperiments("TEST CASE 2", tc2, agingInterval, sjf, acs);
        runExperiments("TEST CASE 3 - CUSTOM", tc3, agingInterval, sjf, acs);
    }

    private static void runDetailedTestCase(String title, List<Process> baseProcesses,
                                            int q, int cs, int agingInterval,
                                            SJFScheduler sjf, ACSScheduler acs) {

        System.out.println("\n==================== " + title + " ====================");

        List<Process> sjfList = MetricsCalculator.cloneProcesses(baseProcesses);
        sjf.run(sjfList, cs, true);
        MetricsCalculator.printMetricsTable("Preemptive SJF - " + title, sjfList);

        List<Process> acsList = MetricsCalculator.cloneProcesses(baseProcesses);
        acs.run(acsList, q, cs, agingInterval, true);
        MetricsCalculator.printMetricsTable("ACS - " + title, acsList);
    }

    private static void runExperiments(String name, List<Process> baseProcesses,
                                       int agingInterval, SJFScheduler sjf, ACSScheduler acs) {
        System.out.println("\n================ EXPERIMENTS SUMMARY (" + name + ") ================");
        int[] quantums = {2, 3, 4};
        int[] csValues = {0, 1, 2};

        for (int cs : csValues) {
            // SJF does not use a quantum, so calculate it only once per CS value.
            List<Process> expSjf = MetricsCalculator.cloneProcesses(baseProcesses);
            sjf.run(expSjf, cs, false);
            MetricsCalculator.printSjfExperimentRow(cs, expSjf);

            for (int q : quantums) {
                List<Process> expAcs = MetricsCalculator.cloneProcesses(baseProcesses);
                acs.run(expAcs, q, cs, agingInterval, false);
                MetricsCalculator.printExperimentRow(q, cs, "ACS", expAcs);
            }
            System.out.println("----------------------------------------------------------------------");
        }
    }

    private static List<Process> createTestCase1() {
        Process.resetCounter();
        List<Process> list = new ArrayList<>();
        list.add(new Process(0, 4, 2)); // P1
        list.add(new Process(1, 7, 3)); // P2
        list.add(new Process(3, 2, 1)); // P3
        return list;
    }

    private static List<Process> createTestCase2() {
        Process.resetCounter();
        List<Process> list = new ArrayList<>();
        list.add(new Process(0, 5, 4)); // P1
        list.add(new Process(1, 6, 2)); // P2
        list.add(new Process(4, 4, 3)); // P3
        return list;
    }

    private static List<Process> createTestCase3() {
        Process.resetCounter();
        List<Process> list = new ArrayList<>();
        list.add(new Process(0, 8, 4)); // P1: CPU-bound, low priority (tests demotion + aging)
        list.add(new Process(1, 2, 2)); // P2: Interactive (finishes in Tier 1)
        list.add(new Process(2, 6, 1)); // P3: CPU-bound, high priority
        list.add(new Process(4, 3, 3)); // P4: Interactive / medium
        list.add(new Process(6, 5, 2)); // P5: Late-arriving CPU-bound
        return list;
    }
}