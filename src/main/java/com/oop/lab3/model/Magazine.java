package com.oop.lab3.model;

import com.oop.lab3.registry.LibraryItemRegistry;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Magazine issue with publisher metadata.
 */
public class Magazine extends LibraryItem {

    static {
        LibraryItemRegistry.register(
                "magazine",
                Magazine.class,
                Magazine::new
        );
    }

    private int issueNumber;
    private String publisher;

    public Magazine() {
        super();
        this.issueNumber = 0;
        this.publisher = "";
    }

    public Magazine(String id, String title, int year, int issueNumber, String publisher) {
        super(id, title, year);
        this.issueNumber = issueNumber;
        this.publisher = publisher != null ? publisher : "";
    }

    @Override
    public String typeId() {
        return "magazine";
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        this.issueNumber = issueNumber;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    @Override
    public Map<String, String> toProperties() {
        Map<String, String> map = new LinkedHashMap<>(super.toProperties());
        map.put("issueNumber", String.valueOf(issueNumber));
        map.put("publisher", publisher);
        return map;
    }

    @Override
    public void fromProperties(Map<String, String> properties) {
        super.fromProperties(properties);
        if (properties == null) {
            return;
        }
        if (properties.containsKey("issueNumber")) {
            try {
                this.issueNumber = Integer.parseInt(properties.get("issueNumber").trim());
            } catch (NumberFormatException ignored) {
                // keep previous value
            }
        }
        if (properties.containsKey("publisher")) {
            this.publisher = properties.get("publisher");
        }
    }
}
