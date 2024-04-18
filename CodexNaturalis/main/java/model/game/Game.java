package main.java.model.game;

import main.java.model.card.ObjectiveCard;
import main.java.model.player.Player;

import java.util.ArrayList;
import java.util.Iterator;

public class Game {
    static final private int maximumPlayers=4;

    private final ArrayList<Player> players;

    private CommonArea commonArea;

    //commonArea and players are created in the lobby: the host decides the parameters, and the lobby passes the players connected.
    public Game(CommonArea commonAreaToAddInTheGame, ArrayList<Player> players){
        commonArea = commonAreaToAddInTheGame;
        this.players = players;
    }

    public boolean joinPlayer(Player playerToJoin){
        if(players.toArray().length<maximumPlayers){
            players.add(playerToJoin);
            return true;
        }
        return false;
    }

    public Game(){
        players = new ArrayList<>();
    }

    public Iterator<Player> getPlayers() {
        return players.iterator();
    }

    public void setUpGame(){
        Iterator<Player> playersIterator=getPlayers();

        ArrayList<ObjectiveCard> obejctiveCards = new ArrayList<>();

        while(playersIterator.hasNext()){
            Player player=playersIterator.next();
            System.out.println(player.toString());
            player.setStarterCard(commonArea.drawFromStarterDeck());
            obejctiveCards.add(commonArea.drawFromObjectiveDeck());
            obejctiveCards.add(commonArea.drawFromObjectiveDeck());
            player.setObjectiveCards(obejctiveCards);
            System.out.println("Player set up complete");
        }
    }

    public CommonArea getCommonArea() {
        return commonArea;
    }
}