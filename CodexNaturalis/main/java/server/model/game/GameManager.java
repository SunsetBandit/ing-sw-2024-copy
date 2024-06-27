package main.java.server.model.game;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;

import com.beust.ah.A;
import main.java.Exceptions.*;
import main.java.server.controller.RMI.GameController;
import main.java.server.controller.Heartbeats;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;

import java.rmi.RemoteException;
import java.util.*;
import java.util.concurrent.*;

/**
 * The class GameManager manage all the games
 * */

public class GameManager implements Serializable{
    /**
     * All the players that are playing
     * */
    private ArrayList<Player> allPlayers;
    /**
     * List of the players that are waiting outside started games
     * */
    private ArrayList<Player> waitingPlayers;
    /**
     * The list of the games
     * */
    private ArrayList<Game> games;
    /**
     * Associates the game to the player
     * */
    private Map<Player, Game> selectedGame;
    /**
     * Associates a GameControllerInterface to his game
     * */
    private Map<GameControllerInterface, Game> gameControllerGameMap;
    /**
     * Number of cancelled games
     * */
    private int cancelledGames=0;
    /**
     * A semaphore
     * */
    Semaphore semaphore = new Semaphore(1);
    /**
     * Heartbeats to monitor the connection
     * */
    private Heartbeats connectionController;
    /**
     * List of crashed players
     * */
    private ArrayList<Player> crashedPlayers;


    /**
     * Constructor:
     * */

    public GameManager(){
        this.allPlayers = new ArrayList<Player>();
        this.waitingPlayers = new ArrayList<Player>();
        this.games = new ArrayList<Game>();
        this.selectedGame = new HashMap<Player, Game>();
        this.gameControllerGameMap= new HashMap<GameControllerInterface, Game>();
        this.crashedPlayers= new ArrayList<Player>();
        this.connectionController = new Heartbeats(this, 4000, 10000);
    }


    /**
     * Checks if the nickname is already taken.
     * @param nickname nickname of the player that we are going to check
     * @throws NicknameAlreadyTakenException Nickname already taken
     * @throws CrashedPlayerReturnException Player in the list of crashed players
     * */
    public synchronized void checkNickname(String nickname) throws NicknameAlreadyTakenException, CrashedPlayerReturnException {
        if (!allPlayers.isEmpty() && getAllPlayers()!=null) {
            for (Player p: crashedPlayers) if (p.getNickname().equals(nickname)){
                throw new CrashedPlayerReturnException("You were in a Game and crashed");
            }
            Iterator<Player> playerIterator = getAllPlayers().iterator();
            while (playerIterator.hasNext()) {
                Player p = playerIterator.next();
                if (p.getNickname().equals(nickname)) {
                    throw new NicknameAlreadyTakenException("Username already taken.");
                }
            }
        }
    }

    /**
     * Sets the nickname of Player
     * @param nickname nickname of the player to check
     * @param client the client associated to the player
     * @throws NicknameAlreadyTakenException Nickname already taken
     * @throws CrashedPlayerReturnException Player in the list of crashed players
     * */
    public synchronized void setNickname(String nickname, SkeletonInterface client) throws NicknameAlreadyTakenException, CrashedPlayerReturnException {
        try{
           try {
               checkNickname(nickname);
           } catch(CrashedPlayerReturnException e){
              if (client!=null) {
                  client.sendConnectionSignal(nickname);
                  findPlayerByNickname(nickname).setClient(client);
               }else{

                  //send connection signal viene chiamato nella classe ClientMainSocket

               }

               findPlayerByNickname(nickname).setCrashed(false);
               System.out.println("Client " + nickname + " riconnesso");
               crashedPlayers.remove(findPlayerByNickname(nickname));
               if(findPlayerByNickname(nickname).getGameState().equals(Player.GameState.LOBBY)){
                   waitingPlayers.add(findPlayerByNickname(nickname));
               }
               throw new CrashedPlayerReturnException("You were in a Game and crashed");
           }
            Player p = new Player(nickname, client);
            waitingPlayers.add(p);
            allPlayers.add(p);
            connectionController.startHeartbeatMonitoring(nickname);

            if (client!=null) {
                client.sendConnectionSignal(nickname);
            }else{
            //send connection signal viene chiamato nella classe ClientMainSocket
        }

        } catch (NicknameAlreadyTakenException e) {
            throw new NicknameAlreadyTakenException("Username already taken.");
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Adds a player to the waiting list.
     * @param player player to check
     * */
    public synchronized void addWaitingPlayer(Player player){
        waitingPlayers.add(player);
    }

    /**
     * Maps a player to the game they want to join.
     * @param nickname the nickname to check
     * @param id the id of the game to check
     * @throws RemoteException Remote exception
     * @throws AlreadyJoinedException the player already joined in the game passed by id
     * @throws GameIsFullException the game is full
     * @throws NoGamesException no games with the id passed
     * @throws GameAlreadyStartedException the game is already started
     * */
    public synchronized void joinGame(int id, String nickname) throws AlreadyJoinedException, GameIsFullException, NoGamesException, GameAlreadyStartedException, RemoteException {
        try {
            semaphore.acquire();
            if (findGameById(id) == null) throw new NoGamesException("There are no games with such id");
            Game game = findGameById(id);
            if (game.isStarted())
                throw new GameAlreadyStartedException("This game has already started, you can't join");
            Player player = findPlayerByNickname(nickname);
            if (selectedGame.containsKey(player)) {
                if (selectedGame.get(player).equals(game)) {
                    throw new AlreadyJoinedException("You already joined this game.");
                }
            }
            if (game.isFull()) {
                throw new GameIsFullException("The selected game is full.");
            }
            //selectedGame.get(player).addToAvailableColors(player.getColor());
            //selectedGame.get(player).removePlayer(player);
            selectedGame.put(player, game);
            game.addPlayer(player);
            refreshLobby();
        } catch (InterruptedException e){
            throw new RuntimeException(e.getMessage());
        } finally{
            semaphore.release();
        }
    }

    /**
     * Given what game to start, it adds the players waiting for that game and starts it
     * @param player the player that want to start the game
     * @param game the game that we want to start
     * @throws NotEnoughPlayersException not enough players to start the game
     * @throws NotTheHostException the player passed is not the host
     * @throws NoPlayersInitializedException no players initialized
     * */
    public synchronized void startGame(Game game, Player player) throws NotEnoughPlayersException, NotTheHostException, NoPlayersInitializedException, RemoteException {
        try {
            semaphore.acquire();
        int playersJoined=0;
            if(player.equals(game.getHost())){
                for(Player p : allPlayers){
                    if(selectedGame.containsKey(p) && selectedGame.get(p).equals(game)){
                        playersJoined++;
                    }
                }
                if(playersJoined >0 && playersJoined <5){//todo >1
                    game.setUpGame();
                    for (Player p: game.getPlayers()){
                        waitingPlayers.remove(p);
                    }
                    findGameControllerByGameId(game.getId()).createChatFile();
                    game.setStarted(true);
                }else{
                    throw new NotEnoughPlayersException("Not enough players to start.");
                }
            }else{
                throw new NotTheHostException("You are not the host.");
            }
        } catch (InterruptedException e){
            throw new RuntimeException(e.getMessage());
        } finally{
            semaphore.release();
        }

    }

    /**
     * Exit from the game passed as a player and pass the label of the host if you are.
     * @param game the game to exit from
     * @param player the player that want to exit from the game
     * @throws GameAlreadyStartedException the game you want to exit from is not already started
     * @throws RemoteException Remote Exception
     * */
    public synchronized void exitGame(Game game, Player player) throws GameAlreadyStartedException, RemoteException {
        try {
            semaphore.acquire();

        if (game.isStarted() && player.getGameState()!= Player.GameState.ENDED)throw new GameAlreadyStartedException("This game has already started, you can't exit");

        if (game.getHost()==player){
            if (game.getPlayers().size()>1){
                game.setHost(game.getPlayers().get(1));
                    if(player.getColor()!=null)game.addToAvailableColors(player.getColor());
                    game.removePlayer(player);
                    selectedGame.remove(player,game);
                    refreshLobby();
                if(player.getGameState()!= Player.GameState.ENDED){
                    if(player.getClient()!=null){
                        game.getHost().getClient().send("\nThe host "+ player.getNickname() + " left the game. You are now the new host"+
                                "\n!start the game when you are ready");
                    } else {
                        game.getHost().getOut().writeObject("send");
                        game.getHost().getOut().writeObject("\"\\nThe host \"+ player.getNickname() + \" left the game. You are now the new host\"+\n" +
                                "                                \"\\n!start the game when you are ready\"");
                        game.getHost().getOut().flush();


                    }
                }
            }else{
                    if(player.getColor()!=null)game.addToAvailableColors(player.getColor());
                findGameControllerByGameId(game.getId()).deleteChatFile();
                    game.removePlayer(player);
                    selectedGame.remove(player,game);
                games.remove(game);
                gameControllerGameMap.remove(game);
                cancelledGames++;
                refreshLobby();
            }
        } else{
            if(player.getColor()!=null)game.addToAvailableColors(player.getColor());
            game.removePlayer(player);
            selectedGame.remove(player,game);
            refreshLobby();
        }

        } catch (InterruptedException e){
            throw new RuntimeException(e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally{
            semaphore.release();
        }

    }

    /**
     * Player Host creates a game
     * @param nickname the nickname of the player that want to create a game
     * @throws RemoteException Remote exception
     * @return the id of the game created
     * */
    public synchronized int createGame(String nickname) throws RemoteException {
        try {
            semaphore.acquire();
        Player host= findPlayerByNickname(nickname);
        int id = games.size()+cancelledGames;
        Game game = new Game(host, id);
        games.add(game);
        selectedGame.put(host, game);
        GameControllerInterface gameController = new GameController(game) {
        };
        gameControllerGameMap.put(gameController, game);
        refreshLobby();
        return id;

        } catch (InterruptedException e){
            throw new RuntimeException(e.getMessage());
        } finally{
            semaphore.release();
        }


    }

    /**
     * Getters
     * */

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

    /**
     * Finds a player by nickname and return null if the player has not been found
     * @param nickname the nickname of the player to find
     * @return the player
     * */
    public Player findPlayerByNickname(String nickname) {
        if (getAllPlayers() != null) {
            for (Player player : getAllPlayers()) {
                if (player.getNickname() != null && player.getNickname().equals(nickname)) {
                    return player;
                }
            }
        }
        return null;
    }

    /**
     * Finds the game by id and return null if the game has not been found
     * @param id id of the game to find
     * @return the game found
     * */
    public Game findGameById(int id) {
        if (games != null) {
            for (Game game : games) {
                if (game.getId() == id) {
                    return game;
                }
            }
        }

        return null;
    }

    /**
     * Finds the game controller by the game's id and return null if the game controller has not been found
     * @param id the id of the game
     * @return the game controller found
     * */
    public GameControllerInterface findGameControllerByGameId(int id) {
        for (Map.Entry<GameControllerInterface, Game> entry : gameControllerGameMap.entrySet()) {
             Game  game = findGameById(id);
            if (entry.getValue().equals(game)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Refreshes the lobby
     * @throws RemoteException Remote exception*/
    private void refreshLobby() throws RemoteException {

          for (Player player: waitingPlayers){
              try{
                  if(!crashedPlayers.contains(player)){
                      if(player.getClient()!=null)player.getClient().drawLobby(this, 2);
//                      else if (player.getHeartbeatSocket()!= null){
//                          System.out.println("tentativo di stampa lobby");
//                          ObjectOutputStream out = player.getOut();
//                          out.writeObject("drawlobby");
//                      }
                  }
              }catch(RemoteException e){
                  System.out.println("eccezione remota "+ player);
                  // aggiungere gestione todo perchè mi manda eccezione ma i crashed player non dovrebbero stare qui
              }
          }

    }

    /**
     * Adds a game to the list of the games
     * @param game the game to add
     * */
    public void addGame(Game game){games.add(game);}

    /**
     * Getters
     * */
    public Heartbeats getConnectionController() {
        return connectionController;
    }

    public ArrayList<Player> getCrashedPlayers() {
        return crashedPlayers;
    }

    public void setCancelledGames(int num){
        cancelledGames = num;
    }

    public void setGames(ArrayList<Game> games){
        this.games = games;
    }

    public void setSelectedGame(HashMap<Player, Game> selectedGame){
        this.selectedGame = selectedGame;
    }

    public Map<GameControllerInterface, Game> getGameControllerGameMap() {
        return gameControllerGameMap;
    }

    public void setAllPlayers(ArrayList<Player> ap){this.allPlayers = ap;}

    public void setGameControllerGameMap(HashMap<GameControllerInterface, Game> gameControllerGameMap){
        this.gameControllerGameMap = gameControllerGameMap;
    }
}
