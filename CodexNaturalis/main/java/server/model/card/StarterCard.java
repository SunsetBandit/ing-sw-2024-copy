package main.java.server.model.card;

import java.io.Serializable;
import java.util.ArrayList;

public class StarterCard extends PlayingCard implements Serializable {
    ArrayList<Item> faceUpItem;
    public StarterCard(){}
    public StarterCard(int id, ArrayList<Item> faceUpCorners,ArrayList<Item> faceUpItem,ArrayList<Item> faceDownCorners,ArrayList<Item> faceDownItem){
        super(id, null, faceDownCorners, faceUpCorners);
        this.faceUpItem=faceUpItem;
    }

    /** Getters and setters.*/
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
