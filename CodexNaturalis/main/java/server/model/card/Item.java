package main.java.server.model.card;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.io.Serializable;

/**
 * The enum Item includes all the type of items that a card can have on the corners
 * */

public enum Item implements Serializable {

    MUSHROOM,
    INSECT,
    ANIMAL,
    PLANT,
    EMPTY,
    BLOCKED,
    QUILL,
    INKWELL,
    MANUSCRIPT,
    CORNERS;

    @JsonValue
    public String toValue() {
        return name();
    }

    @JsonCreator
    public static Item fromValue(String value) {
        return valueOf(value.toUpperCase());
    }
}

