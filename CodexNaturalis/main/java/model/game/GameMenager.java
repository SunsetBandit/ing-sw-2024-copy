package main.java.model.game;

import main.java.model.player.Player;

import java.util.ArrayList;
import java.util.Iterator;

public class GameMenager {

    private ArrayList<Player> players = new ArrayList<Player>();

    private ArrayList<Game> games = new ArrayList<Game>();


    /** this method is going to be implemented in the server */

   /*
   public void chooseNickname(){
        String s;
        while (checkNickname(s) && s == NULL)  s = "input"; //chiede input nickname;
        Player p = new Player(s);
        players.add(p);

    }
/**Main gameplay loop: the player chooses which card to play and places it.
     * Then, the player chooses which deck to draw from, and draws from it.
     * Finally, the next player is set. When the last player in the list finishes the turn, the iterator is reset.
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

     Each player selects the secret objective and places the starter card
    private void firstTurn(){
        ObjectiveCard secretObjective = null; //TODO: ask player which objective
        while(playerIterator.hasNext()){
            Player player = playerIterator.next();
            player.setSecretObjective(secretObjective);
            player.placeStarterCard(player.getHand().next());
        }

    }



    **/

    public boolean checkNickname(String nickname){
        Iterator<Player> playerIterator =getPlayers();
        while (getPlayers().hasNext()) {
            Player p=playerIterator.next();
            if(p.getNickname().equals(nickname)){
                System.out.println("The nickname "+nickname+ " is already taken, please choose another nickname");
                return false;
            }
        }
        return true;
    }

    /** A player is added to the player list.*/
    public void initializeGamePlayer(Player player){
        if(!games.isEmpty()){
            for(Game g: games){
                if(!g.isFull()){
                    g.addPlayer(player);
                    return;
                }
            }
        }
        Game game = new Game(player);
        game.setId(game.getId()+1);
        games.add(game);
    }
    public Iterator<Player> getPlayers() {
        return players.iterator();
    }
}
