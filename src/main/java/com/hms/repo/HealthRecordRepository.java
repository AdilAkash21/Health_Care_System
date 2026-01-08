package com.hms.repo;

import com.google.gson.reflect.TypeToken;
import com.hms.model.HealthRecord;

import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.*;

/**
 * Repository provides CRUD operations for HealthRecord and stores them in records.json.
 */
public class HealthRecordRepository {

    private final JsonStore store;
    private final Path recordsFile;

    // For deserializing List<HealthRecord>
    private static final Type RECORD_LIST_TYPE = new TypeToken<List<HealthRecord>>() {}.getType();

    public HealthRecordRepository(JsonStore store, Path recordsFile) {
        this.store = store;
        this.recordsFile = recordsFile;
    }

    public List<HealthRecord> findAll() {
        List<HealthRecord> list = store.read(recordsFile, RECORD_LIST_TYPE);
        return list != null ? list : new ArrayList<>();
    }

    public Optional<HealthRecord> findById(String id) {
        return findAll().stream()
                .filter(r -> r.getId().equalsIgnoreCase(id))
                .findFirst();
    }

    public List<HealthRecord> searchByName(String namePart) {
        String q = namePart.toLowerCase(Locale.ROOT);
        List<HealthRecord> all = findAll();

        List<HealthRecord> out = new ArrayList<>();
        for (HealthRecord r : all) {
            if (r.getFullName() != null && r.getFullName().toLowerCase(Locale.ROOT).contains(q)) {
                out.add(r);
            }
        }
        return out;
    }

    /**
     * Saves a record. If record exists, it updates it. If not, adds it.
     */
    public void save(HealthRecord record) {
        List<HealthRecord> all = findAll();

        // Replace existing record with same ID
        boolean updated = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equalsIgnoreCase(record.getId())) {
                all.set(i, record);
                updated = true;
                break;
            }
        }
        if (!updated) {
            all.add(record);
        }

        store.write(recordsFile, all);
    }

    public boolean deleteById(String id) {
        List<HealthRecord> all = findAll();
        boolean removed = all.removeIf(r -> r.getId().equalsIgnoreCase(id));
        if (removed) {
            store.write(recordsFile, all);
        }
        return removed;
    }
}
