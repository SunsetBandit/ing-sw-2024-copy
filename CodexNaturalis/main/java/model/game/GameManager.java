package main.java.model.game;

import main.java.model.card.ObjectiveCard;
import main.java.model.card.PlayingCard;
import main.java.model.player.Player;
import main.java.model.player.playarea.PlayableCard;

import java.util.ArrayList;
import java.util.Iterator;

public class GameManager {
    private Game game;
    boolean reached20;
    private Iterator<Player> playerIterator;
    //game is created in the lobby when the host starts the game
    public GameManager(Game game){
        this.game = game;

    }

    /**Main gameplay loop: the player chooses which card to play and places it.
     * Then, the player chooses which deck to draw from, and draws from it.
     * Finally, the next player is set. When the last player in the list finishes the turn, the iterator is reset. **/
    public void gameplayLoop(){
        firstTurn();

        while(!reached20) {
            playerIterator = game.getPlayers();
            while (playerIterator.hasNext()) {
                Player player = playerIterator.next();
                PlayableCard card = null; //TODO: ask player which card to play
                player.place(card);
                //updating score
                player.getPlayerArea().setScore(player.getScore() + player.getPlayerArea().getGridOfCards().collectPointsOfACard(card.getCard()));
                //todo: ask player which deck to draw from
            }
        }
    }

    /** Each player selects the secret objective and places the starter card **/
    private void firstTurn(){
        ObjectiveCard secretObjective = null; //TODO: ask player which objective
        while(playerIterator.hasNext()){
            Player player = playerIterator.next();
            player.setSecretObjective(secretObjective);
            player.placeStarterCard(player.getHand().next());
        }
    }




}
