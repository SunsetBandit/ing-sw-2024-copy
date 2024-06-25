package main.java.server.model.card;


import java.io.Serializable;
import java.util.ArrayList;

/**
 * The class PlayingCard has the attributes of a placeable card
 * */

public class PlayingCard extends Card implements Serializable {

    /**
     * The kingdom of the card
     * */
    private Item kingdom;
    /**
     * The items in the back of the card
     * */
    private ArrayList<Item> faceDownCorners;
    /**
     * The items in the front of the card
     * */
    private ArrayList<Item> faceUpCorners;
    /**
     * A boolean to check the side of the card
     * */
    private boolean side;

    /**
     * The Constructor of PlayingCard:
     * @param id the id of the card
     * @param kingdom the kingdom of the card
     * @param faceUpCorners the item in the front of the card
     * @param faceDownCorners the item in the back of the card
     * */

    public PlayingCard(int id, Item kingdom, ArrayList<Item> faceDownCorners, ArrayList<Item> faceUpCorners) {
        super(id);
        this.kingdom = kingdom;
        this.faceDownCorners = faceDownCorners;
        this.faceUpCorners = faceUpCorners;
    }

    /**
     * Generic constructor
     * */
    public PlayingCard(){}

    /**
     * Getters and setters.
     * */

    public void setKingdom(Item kingdom) {
        this.kingdom = kingdom;
    }

    public Item getKingdom() {
        return kingdom;
    }

    public ArrayList<Item> getFaceUpCorners() {
        return faceUpCorners;
    }

    public void setFaceUpCorners(ArrayList<Item> faceUpCorners) {
        this.faceUpCorners = faceUpCorners;
    }

    public ArrayList<Item> getFaceDownCorners() {
        return faceDownCorners;
    }

    public void setFaceDownCorners(ArrayList<Item> faceDownCorners) {
        this.faceDownCorners = faceDownCorners;
    }

    public boolean isSide() {
        return side;
    }

    public void setSide(boolean side) {this.side = side;}

    @Override
    public String toString() {
        return "PlayingCard{" +
                "kingdom=" + kingdom +
                ", faceDownCorners=" + faceDownCorners +
                ", faceUpCorners=" + faceUpCorners +
                ", side=" + side +
                "} " + super.toString();
    }
}
