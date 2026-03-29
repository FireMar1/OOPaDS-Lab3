package com.oop.lab3.ui;

import com.oop.lab3.model.LibraryItem;
import com.oop.lab3.registry.LibraryItemRegistry;
import com.oop.lab3.serialization.JsonPersistenceService;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Supplier;

/**
 * Text menu for managing the catalog: CRUD, JSON save/load.
 */
public class ConsoleApplication {

    private final List<LibraryItem> items = new ArrayList<>();
    private final JsonPersistenceService persistence = new JsonPersistenceService();
    private final Scanner scanner = new Scanner(System.in);
    private final Map<String, Supplier<Boolean>> menuCommands = new LinkedHashMap<>();

    public ConsoleApplication() {
        /*
         * Menu dispatch uses a map of commands so adding options does not grow
         * a switch/if chain.
         */
        menuCommands.put("1", () -> {
            listItems();
            return true;
        });
        menuCommands.put("2", () -> {
            addItem();
            return true;
        });
        menuCommands.put("3", () -> {
            editItem();
            return true;
        });
        menuCommands.put("4", () -> {
            removeItem();
            return true;
        });
        menuCommands.put("5", () -> {
            saveToFile();
            return true;
        });
        menuCommands.put("6", () -> {
            loadFromFile();
            return true;
        });
        menuCommands.put("0", () -> {
            System.out.println("Goodbye.");
            return false;
        });
    }

    /**
     * Runs the main interaction loop until the user exits.
     */
    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            running = handleChoice(choice);
        }
    }

    private void printBanner() {
        System.out.println("Library catalog — JSON persistence (variant 4)");
        System.out.println("Group index 23 -> (23 mod 5) + 1 = 4 (JSON)");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1) List items");
        System.out.println("2) Add item");
        System.out.println("3) Edit item");
        System.out.println("4) Remove item");
        System.out.println("5) Save to JSON file");
        System.out.println("6) Load from JSON file");
        System.out.println("0) Exit");
        System.out.print("Choice: ");
    }

    private boolean handleChoice(String choice) {
        Supplier<Boolean> command = menuCommands.getOrDefault(choice, () -> {
            System.out.println("Unknown option.");
            return true;
        });
        return command.get();
    }

    private void listItems() {
        if (items.isEmpty()) {
            System.out.println("(empty list)");
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            System.out.println(i + ": " + items.get(i));
        }
    }

    /**
     * Creates a new item using the factory from the registry (no type switches).
     */
    private void addItem() {
        List<LibraryItemRegistry.Registration> types = LibraryItemRegistry.allRegistrations();
        System.out.println("Select type by index:");
        for (int i = 0; i < types.size(); i++) {
            System.out.println(i + " — " + types.get(i).type().getSimpleName());
        }
        System.out.print("Index: ");
        String line = scanner.nextLine().trim();
        int idx;
        try {
            idx = Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
            return;
        }
        if (idx < 0 || idx >= types.size()) {
            System.out.println("Index out of range.");
            return;
        }
        LibraryItem created = types.get(idx).factory().get();
        PropertyMapEditor.editFromConsole(created, scanner);
        items.add(created);
        System.out.println("Added: " + created);
    }

    private void editItem() {
        if (items.isEmpty()) {
            System.out.println("Nothing to edit.");
            return;
        }
        listItems();
        System.out.print("Item index: ");
        String line = scanner.nextLine().trim();
        int idx;
        try {
            idx = Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
            return;
        }
        if (idx < 0 || idx >= items.size()) {
            System.out.println("Index out of range.");
            return;
        }
        LibraryItem item = items.get(idx);
        PropertyMapEditor.editFromConsole(item, scanner);
        System.out.println("Updated: " + item);
    }

    private void removeItem() {
        if (items.isEmpty()) {
            System.out.println("Nothing to remove.");
            return;
        }
        listItems();
        System.out.print("Item index to remove: ");
        String line = scanner.nextLine().trim();
        int idx;
        try {
            idx = Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
            return;
        }
        if (idx < 0 || idx >= items.size()) {
            System.out.println("Index out of range.");
            return;
        }
        LibraryItem removed = items.remove(idx);
        System.out.println("Removed: " + removed);
    }

    private void saveToFile() {
        System.out.print("File path (e.g. catalog.json): ");
        Path path = Paths.get(scanner.nextLine().trim());
        try {
            persistence.save(path, items);
            System.out.println("Saved " + items.size() + " item(s).");
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        System.out.print("File path: ");
        Path path = Paths.get(scanner.nextLine().trim());
        try {
            List<LibraryItem> loaded = persistence.load(path);
            items.clear();
            items.addAll(loaded);
            System.out.println("Loaded " + items.size() + " item(s).");
        } catch (IOException e) {
            System.out.println("Load failed: " + e.getMessage());
        }
    }
}
