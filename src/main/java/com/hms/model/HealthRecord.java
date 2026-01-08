package com.hms.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a health record for a single person.
 * Includes personal info, vitals, and medical history.
 */
public class HealthRecord {
    private String id;                 // Unique ID for record (e.g., UUID string)
    private String fullName;
    private int age;
    private String gender;

    // Common health information
    private double heightCm;
    private double weightKg;
    private double temperatureC;

    // Example: "120/80"
    private String bloodPressure;

    private LocalDate lastUpdated;

    // Medical history entries
    private List<MedicalHistoryEntry> medicalHistory = new ArrayList<>();

    public HealthRecord() {}

    public HealthRecord(String id) {
        this.id = id;
        this.lastUpdated = LocalDate.now();
    }

    // --- Getters / setters ---

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
        touch();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
        touch();
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
        touch();
    }

    public double getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(double heightCm) {
        this.heightCm = heightCm;
        touch();
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        this.weightKg = weightKg;
        touch();
    }

    public double getTemperatureC() {
        return temperatureC;
    }

    public void setTemperatureC(double temperatureC) {
        this.temperatureC = temperatureC;
        touch();
    }

    public String getBloodPressure() {
        return bloodPressure;
    }

    public void setBloodPressure(String bloodPressure) {
        this.bloodPressure = bloodPressure;
        touch();
    }

    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    public List<MedicalHistoryEntry> getMedicalHistory() {
        return medicalHistory;
    }

    public void addMedicalHistory(MedicalHistoryEntry entry) {
        this.medicalHistory.add(entry);
        touch();
    }

    /**
     * Computes BMI = kg / (m^2)
     */
    public double bmi() {
        double m = heightCm / 100.0;
        if (m <= 0) return 0;
        return weightKg / (m * m);
    }

    /**
     * Updates lastUpdated date whenever data changes.
     */
    private void touch() {
        this.lastUpdated = LocalDate.now();
    }
}
