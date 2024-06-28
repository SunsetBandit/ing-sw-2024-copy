package main.java.server.model.card;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * The class ResourceCard is the specific type resource of the cards
 * */

public class ResourceCard extends PlayingCard implements Serializable {

    /**
     * The points of the ResourceCard
     * */
    private int points;

    /**
     * Generic constructor
     * */
    public ResourceCard(){}

    /**
     * The Constructor of ResourceCard:
     * @param id the id of the card
     * @param kingdom the kingdom of the card
     * @param faceUpCorners the item in the front of the card
     * @param faceDownCorners the item in the back of the card
     * @param points the points of the card
     * */

    public ResourceCard(int id, int points, Item kingdom, ArrayList<Item> faceDownCorners, ArrayList<Item> faceUpCorners) {
        super(id, kingdom, faceDownCorners, faceUpCorners);
        this.points=points;
    }

    /**
     * Getters and setters.
     * */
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
