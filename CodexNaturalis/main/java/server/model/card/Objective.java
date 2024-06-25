package main.java.server.model.card;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * The class Objective represents the type of the Objective card and all is parameters
 * */

public class Objective implements Serializable {
    /**
     * The type of the objective card
     * */
    private Type type;
    /**
     * The list of the item you need to place
     * */
    private ArrayList<Item> item;
    /**
     * A boolean to check if the scheme is the symmetricX
     * */
    private boolean symmetricX;
    /**
     * A boolean to check if the scheme is the symmetricY
     * */
    private boolean symmetricY;

    /**
     * Generic constructor
     * */
    public Objective() {
    }

    /**
     * The Constructor of the ObjectiveCard:
     * @param item the list of the item you need
     * @param symmetricX if is symmetricX
     * @param type the type of the objective card
     * @param symmetricY if is symmetricY
     * */

    public Objective(Type type, ArrayList<Item> item, boolean symmetricX, boolean symmetricY) {
        this.type = type;
        this.item = item;
        this.symmetricX = symmetricX;
        this.symmetricY = symmetricY;
    }


    /**
     * Getters and setters.
     * */

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public ArrayList<Item> getItem() {
        return item;
    }

    public void setItem(ArrayList<Item> item) {
        this.item = item;
    }

    public boolean isSymmetricX() {
        return symmetricX;
    }

    public void setSymmetricX(boolean symmetricX) {
        this.symmetricX = symmetricX;
    }

    public boolean isSymmetricY() {
        return symmetricY;
    }

    public void setSymmetricY(boolean symmetricY) {
        this.symmetricY = symmetricY;
    }

    /**
     * This enum represent the four type that an objective card can be
     * */
    static public enum Type {
        DIAGONAL,
        LETTER_L,
        THREE_OBJECTS,
        TWO_OBJECTS;

        @JsonValue
        public String toValue() {
            return name();
        }

        @JsonCreator
        public static Type fromValue(String value) {
            return valueOf(value.toUpperCase());
        }
    }

    @Override
    public String toString() {
        return "Objective{" +
                "type=" + type +
                ", item=" + item +
                ", symmetricX=" + symmetricX +
                ", symmetricY=" + symmetricY +
                '}';
    }
}
