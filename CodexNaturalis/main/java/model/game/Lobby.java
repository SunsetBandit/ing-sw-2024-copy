package main.java.model.game;

import main.java.model.player.Player;

import java.util.ArrayList;
import java.util.Iterator;

public class Lobby {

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

    */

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
        int id=game.getId();
        game.setId(id++);
        games.add(game);
    }
    public Iterator<Player> getPlayers() {
        return players.iterator();
    }
}
