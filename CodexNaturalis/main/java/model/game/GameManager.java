package main.java.model.game;

import main.java.model.card.ObjectiveCard;
import main.java.model.card.PlayingCard;
import main.java.model.player.Player;
import main.java.model.player.playarea.PlayableCard;

import java.util.ArrayList;
import java.util.Iterator;

public class GameManager {
    private Game game;
    private Iterator<Player> playerIterator;
    //game is created in the lobby when the host starts the game
    public GameManager(Game game){
        this.game = game;
        playerIterator = game.getPlayers();
    }
    //main gameplay loop
    public void gameplayLoop(){
        firstTurn();
        while(playerIterator.hasNext()){
            Player player = playerIterator.next();
            PlayableCard card = null; //TODO: da richiedere al player
            player.place(card);
            //updating score
            player.getPlayerArea().setScore(player.getScore() + player.getPlayerArea().getGridOfCards().collectPointsOfACard(card.getCard()));
        }
    }
    //each player selects the secret objective and places the starter card
    private void firstTurn(){
        ObjectiveCard secretObjective = null; //TODO: da richiedere al player
        while(playerIterator.hasNext()){
            Player player = playerIterator.next();
            player.setSecretObjective(secretObjective);
            player.placeStarterCard(player.getHand().next());
        }
    }




}
