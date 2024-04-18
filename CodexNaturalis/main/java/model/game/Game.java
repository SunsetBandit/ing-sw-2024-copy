package main.java.model.game;

import main.java.model.card.ObjectiveCard;
import main.java.model.player.Player;

import java.util.ArrayList;
import java.util.Iterator;

public class Game {
    static final private int maximumPlayers=4;

    private final ArrayList<Player> players;

    private CommonArea commonArea;

    /**The common area and players are created in the lobby, then passed to game to initialise it.*/
    public Game(CommonArea commonAreaToAddInTheGame, ArrayList<Player> players){
        commonArea = commonAreaToAddInTheGame;
        this.players = players;
    }

    /**For each player are drawn one starter card and two objective cards.
     * The starter card is put in the main hand, and the objective card are put in a second hand.
     * During the first turn, the starter card is placed and the secret objective is chosen.
     */
    public void setUpGame(){
        Iterator<Player> playersIterator=getPlayers();

        ArrayList<ObjectiveCard> obejctiveCards = new ArrayList<>();

        while(playersIterator.hasNext()){
            Player player=playersIterator.next();
            player.setStarterCard(commonArea.drawFromStarterDeck());
            obejctiveCards.add(commonArea.drawFromObjectiveDeck());
            obejctiveCards.add(commonArea.drawFromObjectiveDeck());
            player.setObjectiveCards(obejctiveCards);
        }
    }

    /** Getters:*/
    public Iterator<Player> getPlayers() {
        return players.iterator();
    }
    public CommonArea getCommonArea() {
        return commonArea;
    }
}