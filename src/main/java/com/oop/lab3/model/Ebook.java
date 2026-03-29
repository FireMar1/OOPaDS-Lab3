package com.oop.lab3.model;

import com.oop.lab3.registry.LibraryItemRegistry;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Digital book file with format and size metadata.
 */
public class Ebook extends LibraryItem {

    static {
        LibraryItemRegistry.register(
                "ebook",
                Ebook.class,
                Ebook::new
        );
    }

    private String fileFormat;
    private double fileSizeMb;

    public Ebook() {
        super();
        this.fileFormat = "";
        this.fileSizeMb = 0.0;
    }

    public Ebook(String id, String title, int year, String fileFormat, double fileSizeMb) {
        super(id, title, year);
        this.fileFormat = fileFormat != null ? fileFormat : "";
        this.fileSizeMb = fileSizeMb;
    }

    @Override
    public String typeId() {
        return "ebook";
    }

    public String getFileFormat() {
        return fileFormat;
    }

    public void setFileFormat(String fileFormat) {
        this.fileFormat = fileFormat;
    }

    public double getFileSizeMb() {
        return fileSizeMb;
    }

    public void setFileSizeMb(double fileSizeMb) {
        this.fileSizeMb = fileSizeMb;
    }

    @Override
    public Map<String, String> toProperties() {
        Map<String, String> map = new LinkedHashMap<>(super.toProperties());
        map.put("fileFormat", fileFormat);
        map.put("fileSizeMb", String.valueOf(fileSizeMb));
        return map;
    }

    @Override
    public void fromProperties(Map<String, String> properties) {
        super.fromProperties(properties);
        if (properties == null) {
            return;
        }
        if (properties.containsKey("fileFormat")) {
            this.fileFormat = properties.get("fileFormat");
        }
        if (properties.containsKey("fileSizeMb")) {
            try {
                this.fileSizeMb = Double.parseDouble(properties.get("fileSizeMb").trim());
            } catch (NumberFormatException ignored) {
                // keep previous value
            }
        }
    }
}
