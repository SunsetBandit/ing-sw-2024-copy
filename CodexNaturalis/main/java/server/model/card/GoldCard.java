package main.java.server.model.card;

import java.io.Serializable;
import java.util.ArrayList;

public class GoldCard extends PlayingCard implements Serializable {
    private int points;
    private Item reward;
    private ArrayList<Item> cost;

    public GoldCard() {
    }

    public GoldCard(int id, int points, Item kingdom, ArrayList<Item> faceDownCorners, ArrayList<Item> faceUpCorners,
                    Item reward, ArrayList<Item> cost) {
        super(id, kingdom, faceDownCorners, faceUpCorners);
        this.points=points;
        this.reward = reward;
        this.cost = cost;
    }

    /** Getters and setters.*/
    public Item getReward() {
        return reward;
    }

    public void setReward(Item reward) {
        this.reward = reward;
    }

    public ArrayList<Item> getCost() {
        return cost;
    }

    public void setCost(ArrayList<Item> cost) {
        this.cost = cost;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    @Override
    public String toString() {
        return "GoldCard{" +
                "reward=" + reward +
                ", cost=" + cost +
                "} " + super.toString();
    }
}
