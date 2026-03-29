package com.oop.lab3.model;

import com.oop.lab3.registry.LibraryItemRegistry;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Academic journal volume with ISSN and impact factor.
 */
public class Journal extends LibraryItem {

    static {
        LibraryItemRegistry.register(
                "journal",
                Journal.class,
                Journal::new
        );
    }

    private String issn;
    private double impactFactor;

    public Journal() {
        super();
        this.issn = "";
        this.impactFactor = 0.0;
    }

    public Journal(String id, String title, int year, String issn, double impactFactor) {
        super(id, title, year);
        this.issn = issn != null ? issn : "";
        this.impactFactor = impactFactor;
    }

    @Override
    public String typeId() {
        return "journal";
    }

    public String getIssn() {
        return issn;
    }

    public void setIssn(String issn) {
        this.issn = issn;
    }

    public double getImpactFactor() {
        return impactFactor;
    }

    public void setImpactFactor(double impactFactor) {
        this.impactFactor = impactFactor;
    }

    @Override
    public Map<String, String> toProperties() {
        Map<String, String> map = new LinkedHashMap<>(super.toProperties());
        map.put("issn", issn);
        map.put("impactFactor", String.valueOf(impactFactor));
        return map;
    }

    @Override
    public void fromProperties(Map<String, String> properties) {
        super.fromProperties(properties);
        if (properties == null) {
            return;
        }
        if (properties.containsKey("issn")) {
            this.issn = properties.get("issn");
        }
        if (properties.containsKey("impactFactor")) {
            try {
                this.impactFactor = Double.parseDouble(properties.get("impactFactor").trim());
            } catch (NumberFormatException ignored) {
                // keep previous value
            }
        }
    }
}
