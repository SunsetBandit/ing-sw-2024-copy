package main.java.server.model.card;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.io.Serializable;
import java.util.ArrayList;

public class Objective implements Serializable {
    private Type type;
    private ArrayList<Item> item;
    private boolean symmetricX;
    private boolean symmetricY;

    public Objective() {
    }

    public Objective(Type type, ArrayList<Item> item, boolean symmetricX, boolean symmetricY) {
        this.type = type;
        this.item = item;
        this.symmetricX = symmetricX;
        this.symmetricY = symmetricY;
    }


    /** Getters and setters.*/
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
