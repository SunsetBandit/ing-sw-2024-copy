package main.java.server.model.card;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * The class StarterCard is the specific type Starter of the cards
 * */

public class StarterCard extends PlayingCard implements Serializable {

    /**
     * The items in the front, in the center
     * */
    ArrayList<Item> faceUpItem;

    /**
     * Generic Constructor
     * */
    public StarterCard(){}

    /**
     * The Constructor of StarterCard:
     * @param id the id of the card
     * @param faceUpCorners the items in the front of the card
     * @param faceDownCorners the items in the back of the card
     * @param faceDownItem the items in the back, in the center
     * @param faceUpItem  the items in the front,in the center
     * */

    public StarterCard(int id, ArrayList<Item> faceUpCorners,ArrayList<Item> faceUpItem,ArrayList<Item> faceDownCorners,ArrayList<Item> faceDownItem){
        super(id, null, faceDownCorners, faceUpCorners);
        this.faceUpItem=faceUpItem;
    }

    /**
     * Getters and setters.
     * */

    public void setFaceUpItem(ArrayList<Item> faceUpItem) {
        this.faceUpItem = faceUpItem;
    }

    public ArrayList<Item> getFaceUpItem() {
        return faceUpItem;
    }

    @Override
    public String toString() {
        return "StarterCard{faceUpItem=" + faceUpItem + "} " + super.toString();
    }
}
