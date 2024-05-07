package main.java.server.model.game;
import java.io.Serializable;

import main.java.Exceptions.*;
import main.java.server.controller.GameController;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;

import java.rmi.RemoteException;
import java.util.*;

public class GameManager implements Serializable{
    private ArrayList<Player> allPlayers;
    private ArrayList<Player> waitingPlayers;
    private ArrayList<Game> games;
    private Map<Player, Game> selectedGame;
    private Map<GameControllerInterface, Game> gameControllerGameMap;


    /** Constructor */

    public GameManager(){
        this.allPlayers = new ArrayList<Player>();
        this.waitingPlayers = new ArrayList<Player>();
        this.games = new ArrayList<Game>();
        this.selectedGame = new HashMap<Player, Game>();
        this.gameControllerGameMap= new HashMap<GameControllerInterface, Game>();
    }


    /** Checks if the nickname is already taken.*/
    public synchronized void checkNickname(String nickname) throws NicknameAlreadyTakenException {
        if (!allPlayers.isEmpty() && getAllPlayers()!=null) {
            Iterator<Player> playerIterator = getAllPlayers().iterator();
            while (playerIterator.hasNext()) {
                Player p = playerIterator.next();
                if (p.getNickname().equals(nickname)) {
                    throw new NicknameAlreadyTakenException("Username already taken.");
                }
            }
        }
    }

    /** Sets the nickname of Player*/
    public synchronized void setNickname(String nickname, SkeletonInterface client) throws NicknameAlreadyTakenException {
        try{
            checkNickname(nickname);
            Player p = new Player(nickname, client);
            waitingPlayers.add(p);
            allPlayers.add(p);
        } catch (NicknameAlreadyTakenException e) {
            throw new NicknameAlreadyTakenException("Username already taken.");
        }
    }

    /** Adds a player to the waiting list.*/
    public synchronized void addWaitingPlayer(Player player){
        waitingPlayers.add(player);
    }

    /** Maps a player to the game they want to join.*/
    public synchronized void joinGame(int id, String nickname) throws AlreadyJoinedException, GameIsFullException, NoGamesException {

            if(findGameById(id)==null)throw new NoGamesException("There are no games with such id");
            Game game= findGameById(id);
            Player player = findPlayerByNickname(nickname);
            int playersAlreadyJoined=0;
            if (selectedGame.containsKey(player)){
                if(selectedGame.get(player).equals(game)){
                    throw new AlreadyJoinedException("You already joined this game.");
                }
            }

            if (game.isFull()){
                throw new GameIsFullException("The selected game is full.");
            }
            selectedGame.get(player).addToAvailableColors(player.getColor());
            selectedGame.get(player).removePlayer(player);
            selectedGame.put(player, game);
            game.addPlayer(player);
            waitingPlayers.remove(player);
    }

    /** Given what game to start, it adds the players waiting for that game and starts it*/

    public synchronized void startGame(Game game, Player player) throws NotEnoughPlayersException, NotTheHostException, NoPlayersInitializedException{
        int playersJoined=0;
            if(player.equals(game.getHost())){
                for(Player p : allPlayers){
                    if(selectedGame.containsKey(p) && selectedGame.get(p).equals(game)){
                        playersJoined++;
                    }
                }
                if(playersJoined >0 && playersJoined <5){//todo >1
                    game.setUpGame();
                }else{
                    throw new NotEnoughPlayersException("Not enough players to start.");
                }
            }else{
                throw new NotTheHostException("You are not the host.");
            }


    }

    /** Player Host creates a game*/
    public synchronized int createGame(String nickname) throws RemoteException {
        Player host= findPlayerByNickname(nickname);
        int id = games.size();
        Game game = new Game(host, id);
        games.add(game);
        selectedGame.put(host, game);
        waitingPlayers.remove(host);
        GameControllerInterface gameController = new GameController(game) {
        };
        gameControllerGameMap.put(gameController, game);
        return id;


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

    public ArrayList<Game> getGames() throws NoGamesException {
        if (!games.isEmpty()) return games;
        else throw new NoGamesException("there are no available games");
    }

    public Map<Player, Game> getSelectedGame(){ return selectedGame;}

    public Player findPlayerByNickname(String nickname) {
        if (getAllPlayers() != null) {
            for (Player player : getAllPlayers()) {
                if (player.getNickname() != null && player.getNickname().equals(nickname)) {
                    return player; // Restituisci il giocatore se il nickname corrisponde
                }
            }
        }
        return null; // Se il giocatore non è stato trovato
    }

    public Game findGameById(int id) {
        if (games != null) {
            for (Game game : games) {
                if (game.getId() == id) {
                    return game; // Restituisci il gioco se l'ID corrisponde
                }
            }
        }

        return null; // Se il gioco non è stato trovato
    }

    public GameControllerInterface findGameControllerByGameId(int id) {
        for (Map.Entry<GameControllerInterface, Game> entry : gameControllerGameMap.entrySet()) {
             Game  game = findGameById(id);
            if (entry.getValue().equals(game)) {
                return entry.getKey(); // Restituisci il GameController associato al gioco specificato
            }
        }
        return null; // Se non viene trovato alcun GameController per il gioco specificato
    }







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
