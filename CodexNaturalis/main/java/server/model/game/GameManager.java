package main.java.server.model.game;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;

import main.java.Exceptions.*;
import main.java.server.controller.RMI.GameController;
import main.java.server.controller.Heartbeats;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;

import java.rmi.RemoteException;
import java.util.*;
import java.util.concurrent.*;

public class GameManager implements Serializable{

    private ArrayList<Player> allPlayers;
    private ArrayList<Player> waitingPlayers;
    private ArrayList<Game> games;
    private Map<Player, Game> selectedGame;
    private Map<GameControllerInterface, Game> gameControllerGameMap;
    private int cancelledGames=0;
    Semaphore semaphore = new Semaphore(1);

    //following attributes are used for disconnection monitoring
 private Heartbeats connectionController;
 private ArrayList<Player> crashedPlayers;


    /** Constructor */

    public GameManager(){
        this.allPlayers = new ArrayList<Player>();
        this.waitingPlayers = new ArrayList<Player>(); //all the players outside started games
        this.games = new ArrayList<Game>();
        this.selectedGame = new HashMap<Player, Game>();
        this.gameControllerGameMap= new HashMap<GameControllerInterface, Game>();
        //following attributes for disconnection monitoring
        this.crashedPlayers= new ArrayList<Player>();
        this.connectionController = new Heartbeats(this, 4000, 10000);
    }


    /** Checks if the nickname is already taken.*/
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

    /** Sets the nickname of Player*/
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

    /** Adds a player to the waiting list.*/
    public synchronized void addWaitingPlayer(Player player){
        waitingPlayers.add(player);
    }

    /** Maps a player to the game they want to join.*/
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

    /** Given what game to start, it adds the players waiting for that game and starts it*/

    public synchronized void startGame(Game game, Player player) throws NotEnoughPlayersException, NotTheHostException, NoPlayersInitializedException {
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

    /** Player Host creates a game*/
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
                  // aggiungere gestione todo
              }
          }

    }

    public void addGame(Game game){games.add(game);}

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

    public void setGameControllerGameMap(HashMap<GameControllerInterface, Game> gameControllerGameMap){
        this.gameControllerGameMap = gameControllerGameMap;
    }
}
