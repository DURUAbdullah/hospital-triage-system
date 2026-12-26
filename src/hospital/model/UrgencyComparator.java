package hospital.model;

import java.util.Comparator;

/** Urgency first (1 is the most urgent), then arrival time (earlier first). */
public class UrgencyComparator implements Comparator<Patient> {
    @Override
    public int compare(Patient a, Patient b) {
        if (a.getUrgency() != b.getUrgency()) {
            return Integer.compare(a.getUrgency(), b.getUrgency());
        }
        return Integer.compare(a.getArrivalTime(), b.getArrivalTime());
    }
}
