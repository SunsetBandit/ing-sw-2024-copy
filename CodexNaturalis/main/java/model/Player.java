package main.java.model;
import main.java.model.card.*;
import java.util.ArrayList;

public class Player {

    private String nickname;

    private Color color;

    private int score;

    private PlayerArea playerArea;

    private ArrayList<Card> hand;

    private ObjectiveCard objective;

    public Player(){};

    public PlayerArea getPlayerArea() {
        return playerArea;
    }

    public String getNickname() {
        return nickname;
    }

    public Color getColor() {
        return color;
    }

    public int getScore() {
        return score;
    }

    public ObjectiveCard getObjective() {
        return objective;
    }

    public ArrayList<Card> getHand() {
        return hand;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public void setHand(ArrayList<Card> hand) {
        this.hand = hand;
    }

    public void setPlayerArea(PlayerArea playerArea) {
        this.playerArea = playerArea;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public void setObjective(ObjectiveCard objective) {
        this.objective = objective;
    }
}