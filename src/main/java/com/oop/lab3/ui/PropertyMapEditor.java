package com.oop.lab3.ui;

import com.oop.lab3.model.LibraryItem;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Console-driven editing of {@link LibraryItem} fields via property maps.
 */
public final class PropertyMapEditor {

    private PropertyMapEditor() {
    }

    /**
     * Prompts the user for each property; blank input keeps the previous value.
     */
    public static void editFromConsole(LibraryItem item, Scanner scanner) {
        Map<String, String> working = new LinkedHashMap<>(item.toProperties());
        System.out.println("Enter new values or press Enter to keep the current value.");
        for (Map.Entry<String, String> entry : working.entrySet()) {
            System.out.print(entry.getKey() + " [" + entry.getValue() + "]: ");
            String line = scanner.nextLine();
            if (!line.isBlank()) {
                entry.setValue(line);
            }
        }
        item.fromProperties(working);
    }
}
