package main.java.model.game;

import main.java.model.card.ObjectiveCard;
import main.java.model.player.Player;

import java.util.ArrayList;
import java.util.Iterator;

public class Game {
    static final private int maximumPlayers=4;

    private final ArrayList<Player> players;

    private CommonArea commonArea;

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

    public Game(){
        players = new ArrayList<>();
    }

    public Iterator<Player> getPlayers() {
        return players.iterator();
    }

    public void setUpGame(){
        Iterator<Player> playersIterator=getPlayers();
        Player player;
        ArrayList<ObjectiveCard> obejctiveCards = new ArrayList<>();
        while(playersIterator.hasNext()){
            player=playersIterator.next();
            player.setStarterCard(commonArea.drawFromStarterDeck());
            obejctiveCards.add(commonArea.drawFromObjectiveDeck());
            obejctiveCards.add(commonArea.drawFromObjectiveDeck());
            player.setObjectiveCards(obejctiveCards);
        }
    }

    public CommonArea getCommonArea() {
        return commonArea;
    }
}