package main.java.server.model.cardOld;
import java.util.ArrayList;

public class PlayingCard extends Card{
    protected Item kingdom;
    protected int points;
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

    public int getPoints() {
        return points;
    }

    public void setCorners(ArrayList<Item> corners) {
        this.corners = corners;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    @Override
    public String toString() {
        return "PlayingCard{" +
                "kingdom=" + kingdom +
                ", corners=" + corners +
                "} " + super.toString();
    }
}
