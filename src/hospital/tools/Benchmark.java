package hospital.tools;

import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Queue;
import hospital.model.Patient;
import hospital.model.UrgencyComparator;
import hospital.util.InsertionSort;

/** Measures running times for different input sizes. */
public class Benchmark {
    private static final int REPEAT = 20;

    public static void main(String[] args) {
        // warm-up runs (Java is slower the first time)
        run();
        run();
        System.out.println("      N | PriorityQueue ms | FIFO Queue ms | InsertionSort ms");
        System.out.print(run());
    }

    private static String run() {
        StringBuilder table = new StringBuilder();
        for (int n : new int[]{1000, 2000, 4000, 8000, 16000}) {
            Patient[] data = DataGenerator.generate(n, 7);
            double pqTime = 0, fifoTime = 0, sortTime = 0;
            for (int r = 0; r < REPEAT; r++) {
                long start = System.nanoTime();
                MinPQ<Patient> pq = new MinPQ<>(new UrgencyComparator());
                for (Patient p : data) pq.insert(p);
                while (!pq.isEmpty()) pq.delMin();
                pqTime += System.nanoTime() - start;

                start = System.nanoTime();
                Queue<Patient> queue = new Queue<>();
                for (Patient p : data) queue.enqueue(p);
                while (!queue.isEmpty()) queue.dequeue();
                fifoTime += System.nanoTime() - start;

                Patient[] copy = data.clone();
                start = System.nanoTime();
                InsertionSort.sort(copy, new UrgencyComparator());
                sortTime += System.nanoTime() - start;
            }
            table.append(String.format("%7d | %16.3f | %13.3f | %16.3f%n",
                    n, pqTime / REPEAT / 1e6, fifoTime / REPEAT / 1e6, sortTime / REPEAT / 1e6));
        }
        return table.toString();
    }
}
