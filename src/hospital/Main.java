package hospital;

import hospital.model.Patient;
import hospital.service.HospitalSystem;
import hospital.service.Simulation;
import hospital.service.WaitingStats;
import hospital.tools.Benchmark;
import hospital.util.PatientFile;

import java.io.FileNotFoundException;
import java.util.Scanner;

/** Console menu of the application. */
public class Main {
    private static final String DATA = "data/patients.csv";
    private static final Scanner input = new Scanner(System.in);
    private static final HospitalSystem hospital = new HospitalSystem();
    private static Patient[] fileData = new Patient[0];

    public static void main(String[] args) {
        loadData();
        while (true) {
            System.out.println();
            System.out.println("=== HOSPITAL TRIAGE SYSTEM ===  waiting: " + hospital.waitingCount()
                    + "  treated: " + hospital.treatedCount());
            System.out.println("1) Register patient      5) End-of-shift report");
            System.out.println("2) Treat next patient    6) Compare priority queue vs FIFO");
            System.out.println("3) Show waiting list     7) Performance test");
            System.out.println("4) Find patient by ID    0) Exit");
            switch (ask("Choice: ")) {
                case "1": register(); break;
                case "2": treatNext(); break;
                case "3": showWaiting(); break;
                case "4": find(); break;
                case "5": report(); break;
                case "6": compare(); break;
                case "7": Benchmark.main(new String[0]); break;
                case "0": return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static String ask(String question) {
        System.out.print(question);
        return input.hasNextLine() ? input.nextLine().trim() : "0";
    }

    private static void loadData() {
        try {
            fileData = PatientFile.load(DATA);
            hospital.replay(fileData);
            System.out.println("Loaded " + fileData.length + " patients from " + DATA);
        } catch (FileNotFoundException e) {
            System.out.println("File " + DATA + " not found. Starting with an empty system.");
        } catch (IllegalArgumentException e) {
            System.out.println("Data error: " + e.getMessage());
        }
    }

    private static void register() {
        String id = ask("ID: ");
        String name = ask("Name: ");
        String urgency = ask("Urgency (1 = critical ... 5 = non-urgent): ");
        try {
            hospital.register(id, name, Integer.parseInt(urgency));
            System.out.println("Registered.");
        } catch (NumberFormatException e) {
            System.out.println("Error: urgency must be a number.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void treatNext() {
        Patient p = hospital.treatNext();
        System.out.println(p == null ? "Nobody is waiting." : "Now treating: " + p);
    }

    private static void showWaiting() {
        Patient[] list = hospital.waitingList();
        if (list.length == 0) System.out.println("The waiting list is empty.");
        for (Patient p : list) System.out.println(p);
    }

    private static void find() {
        Patient p = hospital.find(ask("ID: "));
        System.out.println(p == null ? "Patient not found." : p.toString());
    }

    private static void report() {
        if (hospital.treatedCount() == 0) {
            System.out.println("No patient has been treated yet.");
            return;
        }
        System.out.println("Patients treated: " + hospital.treatedCount());
        WaitingStats stats = hospital.stats();
        for (int u = 1; u <= 5; u++) {
            System.out.printf("Urgency %d: %3d patients, average wait %.1f min, maximum %d min%n",
                    u, stats.count(u), stats.average(u), stats.maximum(u));
        }
        System.out.println("Longest waits:");
        for (Patient p : hospital.longestWaits(5)) System.out.println(p);
    }

    private static void compare() {
        if (fileData.length == 0) {
            System.out.println("No data to compare.");
            return;
        }
        WaitingStats pq = Simulation.run(fileData, true);
        WaitingStats fifo = Simulation.run(fileData, false);
        System.out.println("Same " + fileData.length + " patients, one doctor, waiting times in minutes");
        System.out.println("Urgency | Patients | PQ average | PQ max | FIFO average | FIFO max");
        for (int u = 1; u <= 5; u++) {
            System.out.printf("%7d | %8d | %10.1f | %6d | %12.1f | %8d%n",
                    u, pq.count(u), pq.average(u), pq.maximum(u), fifo.average(u), fifo.maximum(u));
        }
    }
}
