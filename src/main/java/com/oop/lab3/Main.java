package com.oop.lab3;

import com.oop.lab3.registry.RegisteredTypes;
import com.oop.lab3.ui.ConsoleApplication;
import com.oop.lab3.ui.SwingCatalogFrame;

import java.util.Arrays;

/**
 * Entry point: loads model types, then runs console or optional Swing UI.
 */
public final class Main {

    private Main() {
    }

    /**
     * Program entry. Pass {@code --gui} to open the Swing window; default is console mode.
     */
    public static void main(String[] args) {
        RegisteredTypes.loadAll();

        boolean gui = Arrays.stream(args).anyMatch(a -> "--gui".equalsIgnoreCase(a));

        Runnable start = gui ? SwingCatalogFrame::launch : () -> new ConsoleApplication().run();
        start.run();
    }
}
