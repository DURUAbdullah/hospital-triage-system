package hospital.service;

import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Queue;
import hospital.model.Patient;
import hospital.model.UrgencyComparator;

/** Runs the same patient stream with a priority queue or with a FIFO queue (one doctor). */
public class Simulation {
    /** The patients must be ordered by arrival time. */
    public static WaitingStats run(Patient[] stream, boolean usePriority) {
        MinPQ<Patient> priority = new MinPQ<>(new UrgencyComparator());
        Queue<Patient> fifo = new Queue<>();
        WaitingStats stats = new WaitingStats();
        int time = 0;
        int next = 0; // next patient who has not arrived yet

        for (int served = 0; served < stream.length; served++) {
            // if the room is empty, jump to the next arrival
            if (priority.isEmpty() && fifo.isEmpty()) {
                time = Math.max(time, stream[next].getArrivalTime());
            }
            // everybody who has arrived joins the line
            while (next < stream.length && stream[next].getArrivalTime() <= time) {
                if (usePriority) priority.insert(stream[next]);
                else fifo.enqueue(stream[next]);
                next++;
            }
            Patient p = usePriority ? priority.delMin() : fifo.dequeue();
            stats.add(p.getUrgency(), time - p.getArrivalTime());
            time += HospitalSystem.TREATMENT_MINUTES;
        }
        return stats;
    }
}
