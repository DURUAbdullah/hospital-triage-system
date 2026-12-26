package hospital.model;

/** One patient in the emergency department. Times are minutes from the start of the shift. */
public class Patient {
    private final String id;
    private final String name;
    private final int urgency;      // 1 = critical ... 5 = non-urgent
    private final int arrivalTime;
    private int treatmentTime = -1; // -1 means still waiting

    public Patient(String id, String name, int urgency, int arrivalTime) {
        if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("ID cannot be empty");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be empty");
        if (urgency < 1 || urgency > 5) throw new IllegalArgumentException("Urgency must be between 1 and 5");
        if (arrivalTime < 0) throw new IllegalArgumentException("Arrival time cannot be negative");
        this.id = id.trim();
        this.name = name.trim();
        this.urgency = urgency;
        this.arrivalTime = arrivalTime;
    }

    public String getId()       { return id; }
    public String getName()     { return name; }
    public int getUrgency()     { return urgency; }
    public int getArrivalTime() { return arrivalTime; }
    public boolean isTreated()  { return treatmentTime >= 0; }

    public void startTreatment(int time) {
        treatmentTime = time;
    }

    public int getWaitingTime() {
        return isTreated() ? treatmentTime - arrivalTime : 0;
    }

    @Override
    public String toString() {
        String status = isTreated() ? "TREATED (waited " + getWaitingTime() + " min)" : "WAITING";
        return String.format("%-6s %-20s urgency %d  arrived %4d  %s", id, name, urgency, arrivalTime, status);
    }
}
