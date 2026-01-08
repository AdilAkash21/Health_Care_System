package com.hms.ui;

import com.hms.auth.AuthService;
import com.hms.model.HealthRecord;
import com.hms.service.HealthRecordService;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Console-based UI that allows users to:
 * - login/register
 * - add/update/view/search records
 * - add medical history
 * - generate reports
 */
public class ConsoleUI {

    private final AuthService authService;
    private final HealthRecordService recordService;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI(AuthService authService, HealthRecordService recordService) {
        this.authService = authService;
        this.recordService = recordService;
    }

    public void run() {
        System.out.println("=== Health Management System (Java) ===");

        // Login loop
        if (!authFlow()) {
            System.out.println("Exiting...");
            return;
        }

        // Main menu loop
        while (true) {
            printMenu();
            String choice = prompt("Choose option: ");

            switch (choice) {
                case "1" -> createRecord();
                case "2" -> updateRecord();
                case "3" -> viewRecord();
                case "4" -> listAllRecords();
                case "5" -> searchRecords();
                case "6" -> addMedicalHistory();
                case "7" -> generateReport();
                case "8" -> deleteRecord();
                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private boolean authFlow() {
        while (true) {
            System.out.println("\n1) Login");
            System.out.println("2) Register");
            System.out.println("0) Exit");

            String choice = prompt("Select: ");
            switch (choice) {
                case "1" -> {
                    String u = prompt("Username: ");
                    String p = prompt("Password: ");
                    if (authService.login(u, p)) {
                        System.out.println("Login successful.");
                        return true;
                    }
                    System.out.println("Login failed.");
                }
                case "2" -> {
                    String u = prompt("New username: ");
                    String p = prompt("New password: ");
                    if (authService.register(u, p)) {
                        System.out.println("Registered successfully. You can now login.");
                    } else {
                        System.out.println("Username already exists.");
                    }
                }
                case "0" -> {
                    return false;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1) Create health record");
        System.out.println("2) Update health record");
        System.out.println("3) View health record (by ID)");
        System.out.println("4) List all records");
        System.out.println("5) Search records (by name)");
        System.out.println("6) Add medical history entry");
        System.out.println("7) Generate report (by ID)");
        System.out.println("8) Delete record");
        System.out.println("0) Exit");
    }

    private void createRecord() {
        try {
            HealthRecord r = recordService.createNewRecord();
            fillRecordFields(r);
            recordService.save(r);
            System.out.println("Record created. ID: " + r.getId());
        } catch (Exception e) {
            System.out.println("Error creating record: " + e.getMessage());
        }
    }

    private void updateRecord() {
        String id = prompt("Enter Record ID to update: ");
        HealthRecord r = recordService.findById(id).orElse(null);

        if (r == null) {
            System.out.println("Record not found.");
            return;
        }

        try {
            fillRecordFields(r);
            recordService.save(r);
            System.out.println("Record updated.");
        } catch (Exception e) {
            System.out.println("Error updating record: " + e.getMessage());
        }
    }

    private void viewRecord() {
        String id = prompt("Enter Record ID: ");
        HealthRecord r = recordService.findById(id).orElse(null);
        if (r == null) {
            System.out.println("Record not found.");
            return;
        }

        // Display key info
        System.out.println("\nID: " + r.getId());
        System.out.println("Name: " + r.getFullName());
        System.out.println("Age: " + r.getAge());
        System.out.println("Gender: " + r.getGender());
        System.out.println("Height(cm): " + r.getHeightCm());
        System.out.println("Weight(kg): " + r.getWeightKg());
        System.out.println("BMI: " + String.format("%.2f", r.bmi()));
        System.out.println("Temp(C): " + r.getTemperatureC());
        System.out.println("Blood Pressure: " + r.getBloodPressure());
        System.out.println("Last Updated: " + r.getLastUpdated());
        System.out.println("History entries: " + r.getMedicalHistory().size());
    }

    private void listAllRecords() {
        List<HealthRecord> all = recordService.findAll();
        if (all.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.println("\n--- Records ---");
        for (HealthRecord r : all) {
            System.out.println(r.getId() + " | " + r.getFullName() + " | age " + r.getAge());
        }
    }

    private void searchRecords() {
        String q = prompt("Enter name to search: ");
        List<HealthRecord> results = recordService.searchByName(q);
        if (results.isEmpty()) {
            System.out.println("No matches.");
            return;
        }
        System.out.println("\n--- Matches ---");
        for (HealthRecord r : results) {
            System.out.println(r.getId() + " | " + r.getFullName() + " | age " + r.getAge());
        }
    }

    private void addMedicalHistory() {
        String id = prompt("Enter Record ID: ");
        String dateStr = prompt("Date (YYYY-MM-DD): ");
        String desc = prompt("Description: ");

        try {
            LocalDate date = LocalDate.parse(dateStr);
            recordService.addMedicalHistory(id, date, desc);
            System.out.println("Medical history entry added.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void generateReport() {
        String id = prompt("Enter Record ID: ");
        HealthRecord r = recordService.findById(id).orElse(null);
        if (r == null) {
            System.out.println("Record not found.");
            return;
        }
        System.out.println();
        System.out.println(recordService.generateReport(r));
    }

    private void deleteRecord() {
        String id = prompt("Enter Record ID to delete: ");
        boolean ok = recordService.deleteById(id);
        System.out.println(ok ? "Record deleted." : "Record not found.");
    }

    /**
     * Collects record fields from the user.
     * This method is reused for create and update operations.
     */
    private void fillRecordFields(HealthRecord r) {
        r.setFullName(prompt("Full name: "));
        r.setAge(parseInt(prompt("Age: ")));
        r.setGender(prompt("Gender: "));
        r.setHeightCm(parseDouble(prompt("Height (cm): ")));
        r.setWeightKg(parseDouble(prompt("Weight (kg): ")));
        r.setTemperatureC(parseDouble(prompt("Temperature (C): ")));
        r.setBloodPressure(prompt("Blood Pressure (e.g., 120/80): "));
    }

    private String prompt(String msg) {
        System.out.print(msg);
        return scanner.nextLine().trim();
    }

    private int parseInt(String s) {
        return Integer.parseInt(s.trim());
    }

    private double parseDouble(String s) {
        return Double.parseDouble(s.trim());
    }
}
