package hospital.tools;

import hospital.model.Patient;

import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Random;

/** Creates simulated patient records. The same seed always gives the same data. */
public class DataGenerator {
    private static final String[] FIRST = {"Ali", "Ayse", "Marko", "Elena", "Arben", "Sara", "John", "Amina", "Stefan", "Lina"};
    private static final String[] LAST = {"Yilmaz", "Petrov", "Krasniqi", "Demir", "Stojanov", "Hasani", "Smith", "Kaya"};

    public static Patient[] generate(int n, long seed) {
        Random random = new Random(seed);
        Patient[] patients = new Patient[n];
        int time = 0;
        for (int i = 0; i < n; i++) {
            time += random.nextInt(15); // next arrival after 0-14 minutes
            String name = FIRST[random.nextInt(FIRST.length)] + " " + LAST[random.nextInt(LAST.length)];
            patients[i] = new Patient(String.format("P%03d", i + 1), name, urgency(random), time);
        }
        return patients;
    }

    // 10% level 1, 20% level 2, 30% level 3, 25% level 4, 15% level 5
    private static int urgency(Random random) {
        int r = random.nextInt(100);
        if (r < 10) return 1;
        if (r < 30) return 2;
        if (r < 60) return 3;
        if (r < 85) return 4;
        return 5;
    }

    public static void main(String[] args) throws FileNotFoundException {
        try (PrintWriter out = new PrintWriter("data/patients.csv")) {
            for (Patient p : generate(100, 42)) {
                out.println(p.getId() + "," + p.getName() + "," + p.getUrgency() + "," + p.getArrivalTime());
            }
        }
        System.out.println("100 patients written to data/patients.csv");
    }
}
