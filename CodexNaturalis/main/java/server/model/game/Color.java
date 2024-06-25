package main.java.server.model.game;

import java.io.Serializable;

/** The enum Color represents all the color that a player can choose + the black color
 * that is assigned automatically to the first player
 * */
public enum Color implements Serializable {

    BLACK("BLACK"),
    BLUE("BLUE"),
    RED("RED"),
    GREEN("GREEN"),
    YELLOW("YELLOW");

    /**
     * Abbreviation of the color
     * */
    private final String abbreviation;

    /**
     * Constructor of the color:
     * @param abbreviation abbraviation of the color
     * */

    Color(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    /**
     * Getter
     * */
    public String getAbbreviation() {
        return abbreviation;
    }

    /**
     * Static method to obtain an object Color from a string. If no color matches the abbreviation, return null
     * @param abbreviation the string that has to be compared
     * */
    public static Color getColorByAbbreviation(String abbreviation) {
        for (Color color : Color.values()) {
            if (abbreviation.equalsIgnoreCase(color.getAbbreviation())) {
                return color;
            }
        }

        return null;
    }
}


