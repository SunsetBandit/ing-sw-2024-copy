package main.java.model.game;

import main.java.model.player.Player;

import java.util.ArrayList;

public class Lobby {
    ArrayList<Player> players = new ArrayList<Player>();
    int maximumPlayers;


    //TODO: add method waiting for players


    /** A player is added to the player list.*/
    public boolean joinPlayer(Player playerToJoin){
        if(players.toArray().length<maximumPlayers){
            players.add(playerToJoin);
            return true;
        }
        return false;
    }
}
