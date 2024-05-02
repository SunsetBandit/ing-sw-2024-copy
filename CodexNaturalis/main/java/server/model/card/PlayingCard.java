package main.java.server.model.card;


import java.io.Serializable;
import java.util.ArrayList;

public class PlayingCard extends Card implements Serializable {
    private Item kingdom;
    private ArrayList<Item> faceDownCorners;
    private ArrayList<Item> faceUpCorners;
    private boolean side;

    public PlayingCard(int id, Item kingdom, ArrayList<Item> faceDownCorners, ArrayList<Item> faceUpCorners) {
        super(id);
        this.kingdom = kingdom;
        this.faceDownCorners = faceDownCorners;
        this.faceUpCorners = faceUpCorners;
    }

    public PlayingCard() {}

    /** Getters and setters.*/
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
