package hospital.util;

import edu.princeton.cs.algs4.Queue;
import hospital.model.Patient;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Comparator;
import java.util.Scanner;

/** Reads patients from a CSV file: id,name,urgency,arrivalTime */
public class PatientFile {
    public static Patient[] load(String path) throws FileNotFoundException {
        Queue<Patient> list = new Queue<>();
        try (Scanner file = new Scanner(new File(path), "UTF-8")) {
            while (file.hasNextLine()) {
                String line = file.nextLine().trim();
                if (line.isEmpty()) continue;
                try {
                    String[] part = line.split(",");
                    list.enqueue(new Patient(part[0], part[1],
                            Integer.parseInt(part[2].trim()), Integer.parseInt(part[3].trim())));
                } catch (RuntimeException e) {
                    System.out.println("Skipped bad line: " + line);
                }
            }
        }
        Patient[] patients = new Patient[list.size()];
        for (int i = 0; i < patients.length; i++) patients[i] = list.dequeue();
        InsertionSort.sort(patients, Comparator.comparingInt(Patient::getArrivalTime));
        return patients;
    }
}
