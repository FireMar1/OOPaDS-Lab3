package com.oop.lab3.model;

import com.oop.lab3.registry.LibraryItemRegistry;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Daily or weekly newspaper with circulation statistics.
 */
public class Newspaper extends LibraryItem {

    static {
        LibraryItemRegistry.register(
                "newspaper",
                Newspaper.class,
                Newspaper::new
        );
    }

    private String edition;
    private long circulation;

    public Newspaper() {
        super();
        this.edition = "";
        this.circulation = 0L;
    }

    public Newspaper(String id, String title, int year, String edition, long circulation) {
        super(id, title, year);
        this.edition = edition != null ? edition : "";
        this.circulation = circulation;
    }

    @Override
    public String typeId() {
        return "newspaper";
    }

    public String getEdition() {
        return edition;
    }

    public void setEdition(String edition) {
        this.edition = edition;
    }

    public long getCirculation() {
        return circulation;
    }

    public void setCirculation(long circulation) {
        this.circulation = circulation;
    }

    @Override
    public Map<String, String> toProperties() {
        Map<String, String> map = new LinkedHashMap<>(super.toProperties());
        map.put("edition", edition);
        map.put("circulation", String.valueOf(circulation));
        return map;
    }

    @Override
    public void fromProperties(Map<String, String> properties) {
        super.fromProperties(properties);
        if (properties == null) {
            return;
        }
        if (properties.containsKey("edition")) {
            this.edition = properties.get("edition");
        }
        if (properties.containsKey("circulation")) {
            try {
                this.circulation = Long.parseLong(properties.get("circulation").trim());
            } catch (NumberFormatException ignored) {
                // keep previous value
            }
        }
    }
}
