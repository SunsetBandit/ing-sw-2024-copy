package main.java.model.game;

import main.java.model.card.ObjectiveCard;
import main.java.model.player.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

public class Game {

    private static int id=0;

    private ArrayList<Color> availableColors =new ArrayList<>(Arrays.asList(Color.values()));

    private ArrayList<Player> players;

    private CommonArea commonArea;

    private int maxPlayers;

    private Player host;

    /**The common area and players are created in the lobby, then passed to game to initialise it.*/
    public Game(Player player){
        commonArea  = new CommonArea(2,2,2,
                "main/resources/json/resource.json",
                "main/resources/json/gold.json",
                "main/resources/json/starter.json",
                "main/resources/json/objective.json");
        host = player;
        players.add(host);
        player.setCommonArea(commonArea);
    }

    //TODO: add method waiting for players

    public boolean isFull(){
        return players.size() == maxPlayers;
    }

    public void addPlayer(Player player){
        players.add(player);
        player.setCommonArea(commonArea);
    }



    /**For each player are drawn one starter card and two objective cards.
     * The starter card is put in the main hand, and the objective card are put in a second hand.
     * During the first turn, the starter card is placed and the secret objective is chosen.
     */


    public void setUpGame(){
        Iterator<Player> playersIterator=getPlayers();

        ArrayList<ObjectiveCard> obejectiveCards = new ArrayList<>();

        while(playersIterator.hasNext()){
            Player player=playersIterator.next();
            player.setStarterCard(commonArea.drawFromStarterDeck());
            obejectiveCards.add(commonArea.drawFromObjectiveDeck());
            obejectiveCards.add(commonArea.drawFromObjectiveDeck());
            player.setObjectiveCards(obejectiveCards);
        }
    }

    public static void setId(int id) {
        Game.id = id;
    }

    public static int getId() {
        return id;
    }

    /** Getters:*/

    public Iterator<Player> getPlayers() {
        return players.iterator();
    }

    public CommonArea getCommonArea() {
        return commonArea;
    }
}