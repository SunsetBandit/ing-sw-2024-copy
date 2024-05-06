package main.java.server.model.game;

import java.io.Serializable;

public enum Color implements Serializable {
    BLACK("BLACK"),
    BLUE("BLUE"),
    RED("RED"),
    GREEN("GREEN"),
    YELLOW("YELLOW");
    private final String abbreviation;


   
    Color(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public String getAbbreviation() {
        return abbreviation;
    }

    // Metodo statico per ottenere un oggetto Color a partire da una stringa
    public static Color getColorByAbbreviation(String abbreviation) {
        for (Color color : Color.values()) {
            if (abbreviation.equalsIgnoreCase(color.getAbbreviation())) {
                return color;
            }
        }
        // Se nessun colore corrisponde all'abbreviazione, restituisci null
        return null;
    }
}


