package main.java.server.model.game;

import main.java.Exceptions.*;
import main.java.server.model.player.Player;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class GameManager {
    private ArrayList<Player> allPlayers;
    private ArrayList<Player> waitingPlayers;
    private ArrayList<Game> games;
    private Map<Player, Game> selectedGame;

    /** Constructor */

    public void GameManager(){
        this.allPlayers = new ArrayList<Player>();
        this.waitingPlayers = new ArrayList<Player>();
        this.games = new ArrayList<Game>();
        this.selectedGame = new HashMap<Player, Game>();
    }


    /** Checks if the nickname is already taken.*/
    public void checkNickname(String nickname) throws NicknameAlreadyTakenException {
        Iterator<Player> playerIterator = getAllPlayers().iterator();
        while (playerIterator.hasNext()) {
            Player p=playerIterator.next();
            if(p.getNickname().equals(nickname)){
                throw new NicknameAlreadyTakenException("Username already taken.");
            }
        }
    }

    /** Sets the nickname of Player*/
    public void setNickname(String nickname) throws NicknameAlreadyTakenException {
        try{
            checkNickname(nickname);
            Player p = new Player(nickname);
            waitingPlayers.add(p);
            allPlayers.add(p);
        } catch (NicknameAlreadyTakenException e) {
            throw new NicknameAlreadyTakenException("Username already taken.");
        }
    }

    /** Adds a player to the waiting list.*/
    public void addWaitingPlayer(Player player){
        waitingPlayers.add(player);
    }

    /** Maps a player to the game they want to join.*/
    public void selectGame(Game game, Player player) throws AlreadyJoinedException {
        try {
            int playersAlreadyJoined=0;
            if (selectedGame.containsKey(player)){
                if(selectedGame.get(player).equals(game)){
                    throw new AlreadyJoinedException("You already selected this game.");
                }
            }
            for(Player p : waitingPlayers){
                if(selectedGame.containsKey(p)&&selectedGame.get(p).equals(game)){playersAlreadyJoined++;}
            }
            if (playersAlreadyJoined == 4){
                throw new GameIsFullException("The game is full.");
            }
            selectedGame.put(player, game);
        }catch (AlreadyJoinedException e){
            //send error to player
        }
    }

    /** Given what game to start, it adds the players waiting for that game and starts it*/

    public void startGame(Game game, Player player){
        int playersJoined=0;
        try{
            if(player.equals(game.getHost())){
                for(Player p : waitingPlayers){
                    if(selectedGame.get(p).equals(game)){
                        playersJoined++;
                    }
                }
                if(playersJoined >1 && playersJoined <5){
                    for(Player p : waitingPlayers){
                        if(selectedGame.get(p).equals(game)){
                            game.addPlayer(p);
                            waitingPlayers.remove(p);
                        }
                    }
                    game.setUpGame();
                }else{
                    throw new NotEnoughPlayersException("Not enough players to start.");
                }
            }else{
                throw new NotTheHostException("You are not the host.");
            }

        } catch (NotTheHostException e) {
            //send error to player
        } catch (NotEnoughPlayersException e) {
            //send error to player
        }
    }

    /** Player Host creates a game*/
    public void createGame(Player host){
        Game game = new Game();
        games.add(game);
        game.setHost(host);
        selectedGame.put(host, game);
    }

    /** Getters*/

    public ArrayList<Player> getAllPlayers() {
        return allPlayers;
    }

    public ArrayList<Player> getWaitingPlayers() {
        return waitingPlayers;
    }

    public Game getSelectedGame(Player player){
        return selectedGame.get(player);
    }

    public ArrayList<Game> getGames(){
        return games;
    }

    public Map<Player, Game> getSelectedGame(){ return selectedGame;}










    /** this method is going to be implemented in the server */

   /*
   public void chooseNickname(){
        String s;
        while (checkNickname(s) && s == NULL)  s = "input"; //chiede input nickname;
        Player p = new Player(s);
        waitingPlayers.add(p);

    }
/**Main gameplay loop: the player chooses which card to play and places it.
     * Then, the player chooses which deck to draw from, and draws from it.
     * Finally, the next player is set. When the last player in the list finishes the turn, the iterator is reset.
    public void gameplayLoop(){
        firstTurn();

        while(!reached20) {
            playerIterator = game.getWaitingPlayers();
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


}
