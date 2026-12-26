package hospital.service;

/** Collects the number, total and maximum of waiting times for each urgency level. */
public class WaitingStats {
    private final int[] count = new int[6];   // index 1..5
    private final long[] total = new long[6];
    private final int[] max = new int[6];

    public void add(int urgency, int waitingTime) {
        count[urgency]++;
        total[urgency] += waitingTime;
        max[urgency] = Math.max(max[urgency], waitingTime);
    }

    public int count(int urgency)   { return count[urgency]; }
    public int maximum(int urgency) { return max[urgency]; }

    public double average(int urgency) {
        return count[urgency] == 0 ? 0 : (double) total[urgency] / count[urgency];
    }
}
