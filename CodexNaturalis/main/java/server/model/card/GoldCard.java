package main.java.server.model.card;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * The class Gold card is the specific type Gold of the cards
 * */
public class GoldCard extends PlayingCard implements Serializable {

    /**
     * The points that u can gain from the gold card
     * */
    private int points;
    /**
     * The specific item of the gold card
     * */
    private Item reward;
    /**
     * The cost needed to place gold card
     * */
    private ArrayList<Item> cost;

    /**
     * Generic constructor
     * */
    public GoldCard() {
    }

    /**
     * The Constructor of the gold card:
     * @param id the id of the card
     * @param points the points of the goldcard
     * @param cost the cost needed to place the goldcard
     * @param faceDownCorners the item in the back of the cards
     * @param kingdom the kingdom of the card
     * @param reward the reward of the card
     * @param faceUpCorners the items in the front of the cards
     * */

    public GoldCard(int id, int points, Item kingdom, ArrayList<Item> faceDownCorners, ArrayList<Item> faceUpCorners,
                    Item reward, ArrayList<Item> cost) {
        super(id, kingdom, faceDownCorners, faceUpCorners);
        this.points=points;
        this.reward = reward;
        this.cost = cost;
    }

    /**
     * Getters and setters.
     * */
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
