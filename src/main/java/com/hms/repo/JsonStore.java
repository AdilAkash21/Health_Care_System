package com.hms.repo;

import com.google.gson.*;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.*;

/**
 * JsonStore is a small helper to read/write Java objects as JSON files.
 * This avoids needing a database for a simple Health Management System.
 */
public class JsonStore {

    private final Gson gson;

    public JsonStore() {
        // Gson builder configured for readable JSON output
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(java.time.LocalDate.class, new LocalDateAdapter())
                .create();
    }

    /**
     * Reads JSON from file into a Java object (of the given Type).
     * Returns null if file doesn't exist or is empty.
     */
    public <T> T read(Path file, Type type) {
        try {
            if (!Files.exists(file)) return null;

            String json = Files.readString(file);
            if (json.isBlank()) return null;

            return gson.fromJson(json, type);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + file, e);
        }
    }

    /**
     * Writes a Java object as JSON to a file (creating directories if needed).
     */
    public void write(Path file, Object obj) {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            String json = gson.toJson(obj);
            Files.writeString(file, json, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write file: " + file, e);
        }
    }

    /**
     * Gson adapter for java.time.LocalDate (store as "YYYY-MM-DD").
     */
    private static class LocalDateAdapter implements JsonSerializer<java.time.LocalDate>, JsonDeserializer<java.time.LocalDate> {
        @Override
        public JsonElement serialize(java.time.LocalDate src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.toString());
        }

        @Override
        public java.time.LocalDate deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            return java.time.LocalDate.parse(json.getAsString());
        }
    }
}
