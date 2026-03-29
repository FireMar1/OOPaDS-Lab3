package com.oop.lab3.serialization;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.oop.lab3.model.LibraryItem;
import com.oop.lab3.registry.LibraryItemRegistry;

import java.lang.reflect.Type;

/**
 * Polymorphic Gson adapter: reads/writes a {@code type} field and delegates to the
 * class resolved from {@link LibraryItemRegistry} — no branching on concrete classes.
 */
public class LibraryItemTypeAdapter implements JsonSerializer<LibraryItem>, JsonDeserializer<LibraryItem> {

    private static final String TYPE_PROPERTY = "type";

    /**
     * Plain Gson for field serialization only — avoids recursive invocation of this hierarchy adapter.
     */
    private static final Gson FIELD_GSON = new GsonBuilder().create();

    @Override
    public JsonElement serialize(LibraryItem src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject root = FIELD_GSON.toJsonTree(src).getAsJsonObject();
        String discriminator = LibraryItemRegistry.typeIdFor(src);
        root.addProperty(TYPE_PROPERTY, discriminator);
        return root;
    }

    @Override
    public LibraryItem deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject root = json.getAsJsonObject();
        if (!root.has(TYPE_PROPERTY)) {
            throw new JsonParseException("Missing required property: " + TYPE_PROPERTY);
        }
        String typeId = root.get(TYPE_PROPERTY).getAsString();
        LibraryItemRegistry.Registration registration = LibraryItemRegistry.get(typeId);
        if (registration == null) {
            throw new JsonParseException("Unknown catalog type id: " + typeId);
        }
        return context.deserialize(json, registration.type());
    }
}
