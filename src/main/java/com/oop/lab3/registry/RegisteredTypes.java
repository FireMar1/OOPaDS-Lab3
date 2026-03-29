package com.oop.lab3.registry;

import com.oop.lab3.model.Book;
import com.oop.lab3.model.Ebook;
import com.oop.lab3.model.Journal;
import com.oop.lab3.model.Magazine;
import com.oop.lab3.model.Newspaper;

/**
 * Forces JVM to load concrete model classes so their static {@code register} blocks run
 * before the registry is read. When you add a new {@code LibraryItem} subclass, append
 * its class reference here; serialization and UI logic stay untouched.
 */
public final class RegisteredTypes {

    private RegisteredTypes() {
    }

    /**
     * Touch each known concrete type once to trigger static registration.
     */
    public static void loadAll() {
        /*
         * Iterating Class literals loads each class and runs its static initializers
         * where the type self-registers with LibraryItemRegistry.
         */
        for (Class<?> modelClass : new Class<?>[]{
                Book.class,
                Magazine.class,
                Journal.class,
                Newspaper.class,
                Ebook.class
        }) {
            modelClass.getName();
        }
    }
}
