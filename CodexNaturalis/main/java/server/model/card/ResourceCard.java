package main.java.server.model.card;

import java.io.Serializable;
import java.util.ArrayList;

public class ResourceCard extends PlayingCard implements Serializable {
    private int points;
    public ResourceCard(){}
    public ResourceCard(int id, int points, Item kingdom, ArrayList<Item> faceDownCorners, ArrayList<Item> faceUpCorners) {
        super(id, kingdom, faceDownCorners, faceUpCorners);
        this.points=points;
    }

    /** Getters and setters.*/
    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    @Override
    public String toString() {
        return "ResourceCard{" +
                "points=" + points +
                "} " + super.toString();
    }
}
