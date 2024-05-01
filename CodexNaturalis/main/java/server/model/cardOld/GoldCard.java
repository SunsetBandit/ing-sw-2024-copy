package main.java.server.model.cardOld;
import java.util.ArrayList;

public class GoldCard extends PlayingCard{
    private Reward reward;
    private ArrayList<Item> cost;

    public Reward getReward() {
        return this.reward;
    }

    public ArrayList<Item> getCost() {
        return this.cost;
    }

    public void setReward(Reward reward) {
        this.reward = reward;
    }

    public void setCost(ArrayList<Item> cost) {
        this.cost = cost;
    }

    @Override
    public String toString() {
        return "GoldCard{" +
                "reward=" + reward +
                ", cost=" + cost +
                "} " + super.toString();
    }
}
