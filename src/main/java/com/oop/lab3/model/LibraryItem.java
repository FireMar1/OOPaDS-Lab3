package com.oop.lab3.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Abstract root of the library catalog hierarchy.
 * Concrete types register themselves in the LibraryItemRegistry.
 */
public abstract class LibraryItem {

    private String id;
    private String title;
    private int year;

    /**
     * Default constructor for frameworks and factories; assigns a new random id.
     */
    protected LibraryItem() {
        this.id = UUID.randomUUID().toString();
        this.title = "";
        this.year = 0;
    }

    /**
     * Full constructor used when constructing instances with known field values.
     */
    protected LibraryItem(String id, String title, int year) {
        this.id = id != null ? id : UUID.randomUUID().toString();
        this.title = title != null ? title : "";
        this.year = year;
    }

    /**
     * Discriminator string stored in JSON; must match registry id for this class.
     */
    public abstract String typeId();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    /**
     * Exposes editable fields as a stable key-value map (no reflection).
     */
    public Map<String, String> toProperties() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("title", title);
        map.put("year", String.valueOf(year));
        return map;
    }

    /**
     * Applies values from a property map produced by the UI or console layer.
     */
    public void fromProperties(Map<String, String> properties) {
        if (properties == null) {
            return;
        }
        if (properties.containsKey("id")) {
            this.id = properties.get("id");
        }
        if (properties.containsKey("title")) {
            this.title = properties.get("title");
        }
        if (properties.containsKey("year")) {
            try {
                this.year = Integer.parseInt(properties.get("year").trim());
            } catch (NumberFormatException ignored) {
                // keep previous year on invalid input
            }
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        LibraryItem that = (LibraryItem) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + id + "] " + title + " (" + year + ")";
    }
}
