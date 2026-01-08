package com.hms.model;

import java.time.LocalDate;

/**
 * A single entry in the patient's medical history.
 * Example: "Diagnosed with hypertension" on 2024-01-02.
 */
public class MedicalHistoryEntry {
    private LocalDate date;
    private String description;

    public MedicalHistoryEntry() {}

    public MedicalHistoryEntry(LocalDate date, String description) {
        this.date = date;
        this.description = description;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }
}
