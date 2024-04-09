package main.java.model.card;
import java.util.ArrayList;

public class PlayingCard extends Card{
    protected Item kingdom;
    protected ArrayList<Item> corners;
    public Item getKingdom(){
        return this.kingdom;
    }
    public ArrayList<Item> getCorners(){
        return this.corners;
    }
    public void setKingdom(Item kingdom) {
        this.kingdom = kingdom;
    }
    public void setCorners(ArrayList<Item> corners) {
        this.corners = corners;
    }
    @Override
    public String toString() {
        return "PlayingCard{" +
                "kingdom=" + kingdom +
                ", corners=" + corners +
                "} " + super.toString();
    }
}
