package main.java.model;
import java.util.ArrayList;

public class Game {

    private ArrayList<Player> players;

    private CommonArea commonArea;

    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }
}