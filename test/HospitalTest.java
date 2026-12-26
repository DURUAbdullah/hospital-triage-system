import hospital.model.Patient;
import hospital.service.HospitalSystem;
import hospital.service.Simulation;
import hospital.service.WaitingStats;
import hospital.tools.DataGenerator;
import hospital.util.InsertionSort;

/** Simple tests without extra libraries. Run the main method. */
public class HospitalTest {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        // 1. the most urgent patient is treated first
        HospitalSystem h = new HospitalSystem();
        h.register("A", "Ann", 4);
        h.register("B", "Ben", 1);
        check("urgent patient first", h.treatNext().getId().equals("B"));

        // 2. same urgency: earlier arrival first
        h = new HospitalSystem();
        h.register(new Patient("LATE", "Late", 2, 20));
        h.register(new Patient("EARLY", "Early", 2, 5));
        check("same urgency, earlier first", h.treatNext().getId().equals("EARLY"));

        // 3. empty system
        h = new HospitalSystem();
        check("empty system returns null", h.treatNext() == null && h.waitingList().length == 0);

        // 4. duplicate ID
        h.register("X", "Xena", 3);
        boolean rejected = false;
        try { h.register("X", "Other", 2); } catch (IllegalArgumentException e) { rejected = true; }
        check("duplicate ID rejected", rejected && h.waitingCount() == 1);

        // 5. invalid urgency
        rejected = false;
        try { h.register("Y", "Yan", 9); } catch (IllegalArgumentException e) { rejected = true; }
        check("urgency 9 rejected", rejected);

        // 6. unknown ID
        check("unknown ID returns null", h.find("NOPE") == null);

        // 7. waiting time
        h = new HospitalSystem();
        h.register("A", "Ann", 1);
        h.register("B", "Ben", 1);
        h.treatNext();
        check("second patient waits 10 minutes", h.treatNext().getWaitingTime() == 10);

        // 8. my insertion sort (normal and empty array)
        Integer[] a = {5, 2, 4, 1, 3};
        InsertionSort.sort(a, Integer::compare);
        Integer[] empty = {};
        InsertionSort.sort(empty, Integer::compare);
        check("insertion sort", java.util.Arrays.toString(a).equals("[1, 2, 3, 4, 5]"));

        // 9. critical patients wait less with the priority queue
        Patient[] data = DataGenerator.generate(100, 42);
        check("priority queue helps critical patients",
                Simulation.run(data, true).average(1) < Simulation.run(data, false).average(1));

        // 10. different dataset sizes: every patient is served
        boolean allServed = true;
        for (int n : new int[]{0, 10, 100, 1000}) {
            WaitingStats s = Simulation.run(DataGenerator.generate(n, 1), true);
            int total = 0;
            for (int u = 1; u <= 5; u++) total += s.count(u);
            allServed = allServed && total == n;
        }
        check("all patients served for sizes 0, 10, 100, 1000", allServed);

        // 11. replaying the file in the system gives the same result as the simulation
        h = new HospitalSystem();
        h.replay(DataGenerator.generate(100, 42));
        while (h.treatNext() != null) { }
        WaitingStats expected = Simulation.run(DataGenerator.generate(100, 42), true);
        boolean same = true;
        for (int u = 1; u <= 5; u++) same = same && h.stats().average(u) == expected.average(u);
        check("system and simulation agree", same);

        System.out.println(passed + " passed, " + failed + " failed");
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok) passed++; else failed++;
    }
}
