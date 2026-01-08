package com.hms;

import java.nio.file.Path;

import com.hms.auth.AuthService;
import com.hms.repo.HealthRecordRepository;
import com.hms.repo.JsonStore;
import com.hms.service.HealthRecordService;
import com.hms.ui.ConsoleUI;

/**
 * Entry point for the Health Management System.
 * This wires together the application's dependencies and starts the UI.
 */
public class Main {
    public static void main(String[] args) {
        // Store data in a local "data" folder under project directory
        Path dataDir = Path.of("data");
        Path usersFile = dataDir.resolve("users.json");
        Path recordsFile = dataDir.resolve("records.json");

        // JsonStore handles reading/writing JSON files
        JsonStore store = new JsonStore();

        // Repository provides CRUD methods on HealthRecord data
        HealthRecordRepository repository = new HealthRecordRepository(store, recordsFile);

        // Service contains business logic (validation, report generation, etc.)
        HealthRecordService recordService = new HealthRecordService(repository);

        // AuthService provides login and user management
        AuthService authService = new AuthService(store, usersFile);

        // Console UI interacts with the user
        ConsoleUI ui = new ConsoleUI(authService, recordService);

        // Run the application
        ui.run();
    }
}
