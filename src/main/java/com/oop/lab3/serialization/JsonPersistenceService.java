package com.oop.lab3.serialization;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.oop.lab3.model.LibraryItem;
import com.oop.lab3.registry.RegisteredTypes;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads a list of {@link LibraryItem} objects as JSON (variant 4).
 */
public class JsonPersistenceService {

    private final Gson gson;

    /**
     * Builds Gson with polymorphic support for the catalog hierarchy.
     */
    public JsonPersistenceService() {
        RegisteredTypes.loadAll();
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeHierarchyAdapter(LibraryItem.class, new LibraryItemTypeAdapter())
                .create();
    }

    /**
     * Serializes the full list to UTF-8 JSON on disk.
     */
    public void save(Path file, List<LibraryItem> items) throws IOException {
        Type listType = new TypeToken<List<LibraryItem>>() {
        }.getType();
        String json = gson.toJson(items, listType);
        Files.writeString(file, json, StandardCharsets.UTF_8);
    }

    /**
     * Reads UTF-8 JSON and rebuilds the in-memory list (empty file yields empty list).
     */
    public List<LibraryItem> load(Path file) throws IOException {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        String json = Files.readString(file, StandardCharsets.UTF_8).trim();
        if (json.isEmpty()) {
            return new ArrayList<>();
        }
        Type listType = new TypeToken<List<LibraryItem>>() {
        }.getType();
        List<LibraryItem> result = gson.fromJson(json, listType);
        return result != null ? result : new ArrayList<>();
    }
}
