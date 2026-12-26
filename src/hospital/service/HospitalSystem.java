package hospital.service;

import edu.princeton.cs.algs4.MaxPQ;
import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.SeparateChainingHashST;
import hospital.model.Patient;
import hospital.model.UrgencyComparator;
import hospital.util.InsertionSort;

import java.util.Comparator;

/** The triage system: registration, waiting list, treatment and reports. */
public class HospitalSystem {
    public static final int TREATMENT_MINUTES = 10;

    private final SeparateChainingHashST<String, Patient> patients = new SeparateChainingHashST<>();
    private final MinPQ<Patient> waiting = new MinPQ<>(new UrgencyComparator());
    private final Queue<Patient> treated = new Queue<>();
    private int clock = 0; // time when the doctor is free
    private int now = 0;   // current time of the shift

    /** Registers a patient who arrives now. */
    public void register(String id, String name, int urgency) {
        register(new Patient(id, name, urgency, now));
    }

    public void register(Patient p) {
        if (patients.contains(p.getId())) {
            throw new IllegalArgumentException("A patient with ID " + p.getId() + " already exists");
        }
        // an idle doctor cannot start before the patient arrives
        if (waiting.isEmpty()) clock = Math.max(clock, p.getArrivalTime());
        now = Math.max(now, p.getArrivalTime());
        patients.put(p.getId(), p);
        waiting.insert(p);
    }

    /** Replays recorded arrivals (ordered by time). The doctor keeps treating between arrivals. */
    public void replay(Patient[] stream) {
        for (Patient p : stream) {
            while (!waiting.isEmpty() && clock < p.getArrivalTime()) treatNext();
            register(p);
        }
    }

    /** Treats the most urgent patient. Returns null if nobody is waiting. */
    public Patient treatNext() {
        if (waiting.isEmpty()) return null;
        Patient p = waiting.delMin();
        p.startTreatment(clock);
        now = Math.max(now, clock);
        clock += TREATMENT_MINUTES;
        treated.enqueue(p);
        return p;
    }

    /** Returns null if there is no patient with this ID. */
    public Patient find(String id) {
        return id == null ? null : patients.get(id.trim());
    }

    public int waitingCount() { return waiting.size(); }
    public int treatedCount() { return treated.size(); }

    /** Waiting patients in the order they will be treated. */
    public Patient[] waitingList() {
        Patient[] list = new Patient[waiting.size()];
        int i = 0;
        for (Patient p : waiting) list[i++] = p;
        InsertionSort.sort(list, new UrgencyComparator());
        return list;
    }

    public WaitingStats stats() {
        WaitingStats stats = new WaitingStats();
        for (Patient p : treated) stats.add(p.getUrgency(), p.getWaitingTime());
        return stats;
    }

    /** The k treated patients who waited the longest. */
    public Patient[] longestWaits(int k) {
        MaxPQ<Patient> pq = new MaxPQ<>(Comparator.comparingInt(Patient::getWaitingTime));
        for (Patient p : treated) pq.insert(p);
        Patient[] result = new Patient[Math.min(k, pq.size())];
        for (int i = 0; i < result.length; i++) result[i] = pq.delMax();
        return result;
    }
}
