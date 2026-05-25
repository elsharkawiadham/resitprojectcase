package app;

import database.DatabaseManager;
import service.PatientService;
import service.AlertService;

import java.util.*;
import java.sql.ResultSet;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        String RED = "\u001B[31m";
        String RESET = "\u001B[0m";

        DatabaseManager db = new DatabaseManager();
        db.connect();
        db.createTables();

        // Load data
        db.loadLabResultGroupCSV("data/LabResultGroup.csv");
        db.loadLabResultCSV("data/LabResult.csv");
        db.loadMeasurementCSV("data/Measurement.csv");

        PatientService service = new PatientService(db.getConnection());
        AlertService alertService = new AlertService();

        while (true) {

            System.out.println("\n==============================");
            System.out.println("     PATIENT SYSTEM MENU");
            System.out.println("==============================");
            System.out.println("1. Show All Patients");
            System.out.println("2. Search Patient by ID");
            System.out.println("3. Show Valid Patients Only");
            System.out.println("4. Show Critical Patients");
            System.out.println("5. Show Patients with Few Results");
            System.out.println("6. Exit");
            System.out.print("Choose option: ");

            // Safe input handling
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next();
                continue;
            }

            int option = scanner.nextInt();


            // OPTION 1: Show all patients
            if (option == 1) {

                List<String> patients = new ArrayList<>();

                try {
                    ResultSet rs = service.getAllPatients();

                    System.out.println("\n--- PATIENT LIST ---");

                    int index = 1;

                    while (rs.next()) {
                        String id = rs.getString("patientId");
                        patients.add(id);

                        if (service.isPatientValid(id)) {
                            System.out.println(index + ". " + id);
                        } else {
                            System.out.println(index + ". " + RED + id + "invalid" + RESET);
                        }

                        index++;
                    }

                    System.out.print("\nSelect patient number: ");

                    if (!scanner.hasNextInt()) {
                        System.out.println("Invalid input.");
                        scanner.next();
                        continue;
                    }

                    int choice = scanner.nextInt();

                    if (choice > 0 && choice <= patients.size()) {

                        String selected = patients.get(choice - 1);

                        if (!service.isPatientValid(selected)) {
                            System.out.println("Cannot analyze this patient (invalid data)");
                            continue;
                        }

                        System.out.println("\n--- PATIENT DATA ---");
                        service.getPatientMeasurements(selected);

                    } else {
                        System.out.println("Invalid selection.");
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            // OPTION 2: Search by ID
            else if (option == 2) {

                System.out.print("Enter patient ID: ");
                String patientId = scanner.next();

                if (!service.isPatientValid(patientId)) {
                    System.out.println("Invalid or no data for this patient");
                } else {
                    System.out.println("\n--- PATIENT DATA ---");
                    service.getPatientMeasurements(patientId);
                }
            }

            // OPTION 3: Only valid patients
            else if (option == 3) {

                List<String> patients = new ArrayList<>();

                try {
                    ResultSet rs = service.getAllPatients();

                    System.out.println("\n--- VALID PATIENTS ---");

                    int index = 1;

                    while (rs.next()) {
                        String id = rs.getString("patientId");

                        if (service.isPatientValid(id)) {
                            patients.add(id);
                            System.out.println(index + ". " + id);
                            index++;
                        }
                    }

                    if (patients.isEmpty()) {
                        System.out.println("No valid patients found.");
                        continue;
                    }

                    System.out.print("\nSelect patient number: ");

                    if (!scanner.hasNextInt()) {
                        System.out.println("Invalid input.");
                        scanner.next();
                        continue;
                    }

                    int choice = scanner.nextInt();

                    if (choice > 0 && choice <= patients.size()) {
                        System.out.println("\n--- PATIENT DATA ---");
                        service.getPatientMeasurements(patients.get(choice - 1));
                    } else {
                        System.out.println("Invalid selection.");
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
                      // OPTION 4 — Critical patients
            else if (option == 4) {

                List<String> patients = service.getCriticalPatients();

                if (patients.isEmpty()) {
                    System.out.println("No critical patients found.");
                    continue;
                }

                System.out.println("\n--- CRITICAL PATIENTS ---");

                for (int i = 0; i < patients.size(); i++) {
                    System.out.println((i + 1) + ". " + patients.get(i));
                }

                System.out.print("\nSelect patient number: ");
                int choice = scanner.nextInt();

                if (choice > 0 && choice <= patients.size()) {

                    String selected = patients.get(choice - 1);

                    alertService.saveMessage(
                            selected,
                            "Critical values detected. Immediate attention required."
                    );

                    System.out.println("Alert saved successfully.");

                } else {
                    System.out.println("Invalid selection.");
                }
            }

            // OPTION 5 — Few results
            else if (option == 5) {

                List<String> patients = service.getPatientsWithFewResults();

                if (patients.isEmpty()) {
                    System.out.println("No patients with insufficient data.");
                    continue;
                }

                System.out.println("\n--- PATIENTS WITH FEW RESULTS ---");

                for (int i = 0; i < patients.size(); i++) {
                    System.out.println((i + 1) + ". " + patients.get(i));
                }

                System.out.print("\nSelect patient number: ");
                int choice = scanner.nextInt();

                if (choice > 0 && choice <= patients.size()) {

                    String selected = patients.get(choice - 1);

                    alertService.saveMessage(
                            selected,
                            "Insufficient data. Patient should book a test."
                    );

                    System.out.println("Message saved successfully.");

                } else {
                    System.out.println("Invalid selection.");
                }
            }

            // EXIT
            else if (option == 6) {
                System.out.println("Exiting...");
                break;
            }

            else {
                System.out.println("Invalid option.");
            }
        }

        scanner.close();
    }
}