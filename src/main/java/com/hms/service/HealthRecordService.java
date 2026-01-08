package com.hms.service;

import com.hms.model.HealthRecord;
import com.hms.model.MedicalHistoryEntry;
import com.hms.repo.HealthRecordRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Business logic for health record operations.
 * Keeps validation and reporting out of the UI.
 */
public class HealthRecordService {

    private final HealthRecordRepository repo;

    public HealthRecordService(HealthRecordRepository repo) {
        this.repo = repo;
    }

    /**
     * Creates a new empty HealthRecord with a unique ID.
     */
    public HealthRecord createNewRecord() {
        return new HealthRecord(UUID.randomUUID().toString());
    }

    public void save(HealthRecord record) {
        validate(record);
        repo.save(record);
    }

    public Optional<HealthRecord> findById(String id) {
        return repo.findById(id);
    }

    public List<HealthRecord> findAll() {
        return repo.findAll();
    }

    public List<HealthRecord> searchByName(String namePart) {
        return repo.searchByName(namePart);
    }

    public boolean deleteById(String id) {
        return repo.deleteById(id);
    }

    public void addMedicalHistory(String recordId, LocalDate date, String description) {
        HealthRecord record = repo.findById(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Record not found: " + recordId));

        record.addMedicalHistory(new MedicalHistoryEntry(date, description));
        repo.save(record);
    }

    /**
     * Generates a readable text report for a single record.
     */
    public String generateReport(HealthRecord r) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Health Report ===\n");
        sb.append("Record ID: ").append(r.getId()).append("\n");
        sb.append("Name: ").append(nullSafe(r.getFullName())).append("\n");
        sb.append("Age: ").append(r.getAge()).append("\n");
        sb.append("Gender: ").append(nullSafe(r.getGender())).append("\n\n");

        sb.append("Vitals:\n");
        sb.append("- Height (cm): ").append(r.getHeightCm()).append("\n");
        sb.append("- Weight (kg): ").append(r.getWeightKg()).append("\n");
        sb.append("- BMI: ").append(String.format("%.2f", r.bmi())).append("\n");
        sb.append("- Temperature (C): ").append(r.getTemperatureC()).append("\n");
        sb.append("- Blood Pressure: ").append(nullSafe(r.getBloodPressure())).append("\n\n");

        sb.append("Medical History:\n");
        if (r.getMedicalHistory().isEmpty()) {
            sb.append("- (none)\n");
        } else {
            for (var entry : r.getMedicalHistory()) {
                sb.append("- ").append(entry.getDate()).append(": ").append(entry.getDescription()).append("\n");
            }
        }

        sb.append("\nLast Updated: ").append(r.getLastUpdated()).append("\n");
        return sb.toString();
    }

    /**
     * Basic validation to keep data consistent.
     */
    private void validate(HealthRecord r) {
        if (r.getFullName() == null || r.getFullName().isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (r.getAge() < 0 || r.getAge() > 150) {
            throw new IllegalArgumentException("Age must be between 0 and 150.");
        }
        if (r.getHeightCm() < 30 || r.getHeightCm() > 250) {
            throw new IllegalArgumentException("Height (cm) must be realistic (30..250).");
        }
        if (r.getWeightKg() < 1 || r.getWeightKg() > 500) {
            throw new IllegalArgumentException("Weight (kg) must be realistic (1..500).");
        }
        // Temperature and blood pressure are not strictly validated here; can be extended.
    }

    private String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
