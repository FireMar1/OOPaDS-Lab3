package com.oop.lab3.model;

import com.oop.lab3.registry.LibraryItemRegistry;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Printed or electronic book entry in the catalog.
 */
public class Book extends LibraryItem {

    static {
        LibraryItemRegistry.register(
                "book",
                Book.class,
                Book::new
        );
    }

    private String author;
    private int pages;

    public Book() {
        super();
        this.author = "";
        this.pages = 0;
    }

    public Book(String id, String title, int year, String author, int pages) {
        super(id, title, year);
        this.author = author != null ? author : "";
        this.pages = pages;
    }

    @Override
    public String typeId() {
        return "book";
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        this.pages = pages;
    }

    @Override
    public Map<String, String> toProperties() {
        Map<String, String> map = new LinkedHashMap<>(super.toProperties());
        map.put("author", author);
        map.put("pages", String.valueOf(pages));
        return map;
    }

    @Override
    public void fromProperties(Map<String, String> properties) {
        super.fromProperties(properties);
        if (properties == null) {
            return;
        }
        if (properties.containsKey("author")) {
            this.author = properties.get("author");
        }
        if (properties.containsKey("pages")) {
            try {
                this.pages = Integer.parseInt(properties.get("pages").trim());
            } catch (NumberFormatException ignored) {
                // keep previous value
            }
        }
    }
}
