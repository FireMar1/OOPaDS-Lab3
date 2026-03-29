package com.oop.lab3.registry;

import com.oop.lab3.model.LibraryItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Central registry mapping JSON type ids to concrete classes and default factories.
 * New subclasses register themselves in a static initializer; serialization code
 * only uses this map, so it stays unchanged when new types are added.
 */
public final class LibraryItemRegistry {

    private static final Map<String, Registration> BY_TYPE_ID = new LinkedHashMap<>();
    private static final Map<Class<? extends LibraryItem>, String> CLASS_TO_TYPE_ID = new HashMap<>();

    private LibraryItemRegistry() {
    }

    /**
     * Called from each concrete {@link LibraryItem} static block.
     *
     * @param typeId   stable string stored in JSON
     * @param type     concrete runtime class
     * @param factory  creates a default instance (e.g. for UI "add")
     */
    public static void register(String typeId, Class<? extends LibraryItem> type, Supplier<? extends LibraryItem> factory) {
        BY_TYPE_ID.put(typeId, new Registration(typeId, type, factory));
        CLASS_TO_TYPE_ID.put(type, typeId);
    }

    /**
     * Returns registration for JSON deserialization.
     */
    public static Registration get(String typeId) {
        return BY_TYPE_ID.get(typeId);
    }

    /**
     * Immutable snapshot of all registered types (order preserved).
     */
    public static List<Registration> allRegistrations() {
        return Collections.unmodifiableList(new ArrayList<>(BY_TYPE_ID.values()));
    }

    /**
     * Resolves the JSON discriminator for a runtime instance using the class object.
     */
    public static String typeIdFor(LibraryItem item) {
        String id = CLASS_TO_TYPE_ID.get(item.getClass());
        return id != null ? id : item.typeId();
    }

    /**
     * Holds metadata for one concrete catalog type.
     */
    public record Registration(String typeId, Class<? extends LibraryItem> type, Supplier<? extends LibraryItem> factory) {
    }
}
