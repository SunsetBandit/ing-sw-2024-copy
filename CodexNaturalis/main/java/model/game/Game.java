package main.java.model.game;
import main.java.model.player.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Game {
    static final private int maximumPlayers=4;

    private final ArrayList<Player> players;

    private final CommonArea commonArea;

    public Game(CommonArea commonAreaToAddInTheGame){
        commonArea = commonAreaToAddInTheGame;
        players = new ArrayList<>();
    }

    public boolean joinPlayer(Player playerToJoin){
        if(players.toArray().length<maximumPlayers){
            players.add(playerToJoin);
            return true;
        }
        return false;
    }

    public Iterator<Player> getPlayers() {
        return players.iterator();
    }

    public CommonArea getCommonArea() {
        return commonArea;
    }
}