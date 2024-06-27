package main.java.server.controller.RMI;

import main.java.Exceptions.*;
import main.java.server.model.game.Color;
import main.java.server.model.game.GameManager;

import java.io.Serializable;
import java.net.Socket;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import main.java.server.model.game.GameNotifier;
import main.java.server.remoteInterfaces.*;

/**
 * The GameManagerController class provides remote methods for managing and controlling games.
 * It acts as a bridge between the remote clients and the server-side game management logic.
 */
public class GameManagerController extends UnicastRemoteObject implements Serializable, GameManagerControllerInterface {


    public  GameManager gameManager;
    //
    /**
     * Constructs a new GameManagerController and initializes the GameManager.
     *
     * @throws RemoteException if an RMI error occurs.
     */
    public GameManagerController()throws RemoteException{
        this.gameManager= new GameManager();
    }

    /**
     * Sets the nickname for a client.
     *
     * @param nickname the nickname to set.
     * @param client the client for whom the nickname is being set.
     * @throws RemoteException if an RMI error occurs.
     * @throws NicknameAlreadyTakenException if the nickname is already taken.
     * @throws CrashedPlayerReturnException if a crashed player tries to return with the same nickname.
     */
    public synchronized void setNickname(String nickname, SkeletonInterface client) throws RemoteException, NicknameAlreadyTakenException, CrashedPlayerReturnException {
        try {
            gameManager.setNickname(nickname, client);

        } catch (NicknameAlreadyTakenException e) {
            throw new NicknameAlreadyTakenException("Username already taken.");
        }
    }

    /**
     * Prints a message in the server console.
     *
     * @param s the message to send.
     * @throws RemoteException if an RMI error occurs.
     */
    public synchronized void send(String s) throws RemoteException{
        System.out.println(s);
    }

    /**
     * Allows a player to join a game.
     *
     * @param id the ID of the game to join.
     * @param nickname the nickname of the player.
     * @throws RemoteException if an RMI error occurs.
     * @throws AlreadyJoinedException if the player has already joined the game.
     * @throws GameIsFullException if the game is full.
     * @throws NoGamesException if there are no games with the given ID.
     * @throws GameAlreadyStartedException if the game has already started.
     */
    public synchronized void joinGame(int id, String nickname) throws RemoteException, AlreadyJoinedException, GameIsFullException, NoGamesException, GameAlreadyStartedException {
        try{
            gameManager.joinGame(id, nickname);
        }
        catch (AlreadyJoinedException e){
            throw new AlreadyJoinedException("You already joined this game.");
        }
        catch (GameIsFullException e){
            throw new GameIsFullException("The selected game is full.");
        }
        catch (NoGamesException e) {
            throw new NoGamesException("There is no game with such id");
        }
    }

    /**
     * Creates a new game and sets the creator's nickname.
     *
     * @param nickname the nickname of the game creator.
     * @return the ID of the newly created game.
     * @throws RemoteException if an RMI error occurs.
     */
    public synchronized int createGame(String nickname) throws RemoteException {

       return gameManager.createGame(nickname);
    }


    /**
     * Gets the current GameManager instance.
     *
     * @return the current GameManager instance.
     * @throws RemoteException if an RMI error occurs.
     */
    //getter
    public synchronized GameManager getGameManager() throws RemoteException {
        return gameManager;
    }

    /**
     * Shows a list of existing games.
     *
     * @return a string representation of available games.
     * @throws NoGamesException if there are no available games.
     */
    public synchronized String showGames() throws NoGamesException {
       try{
           return gameManager.getGames().toString();
       } catch (NoGamesException e){
           throw new NoGamesException("there are no available games");
       }
    }

    /**
     * Shows available colors for a specific game.
     *
     * @param id the ID of the game.
     * @return a string representation of available colors.
     * @throws RemoteException if an RMI error occurs.
     */
    public synchronized String showColors(int id) throws RemoteException
    {
        return gameManager.findGameById(id).getAvailableColors().toString();
    }

    /**
     * Sets the color for a player in a specific game.
     *
     * @param id the ID of the game.
     * @param nickname the nickname of the player.
     * @param color the color to set.
     * @throws RemoteException if an RMI error occurs.
     * @throws ColorAlreadyTakenException if the color is already taken.
     * @throws BlackColorException if the black color is chosen, which might be prohibited.
     * @throws PlayerUndefinedException if the player is not defined.
     */
    public synchronized void setColor(int id, String nickname, String color) throws RemoteException, ColorAlreadyTakenException, BlackColorException, PlayerUndefinedException {
        gameManager.findGameById(id).setColorOfAPlayer(gameManager.findPlayerByNickname(nickname), Color.getColorByAbbreviation(color));
    }

    /**
     * Starts the game for a specific player.
     *
     * @param nickname the nickname of the player starting the game.
     * @throws RemoteException if an RMI error occurs.
     * @throws NotTheHostException if the player is not the host of the game.
     * @throws NotEnoughPlayersException if there are not enough players to start the game.
     * @throws NoPlayersInitializedException if no players have been initialized.
     */
    public synchronized void startGame(String nickname) throws RemoteException, NotTheHostException, NotEnoughPlayersException, NoPlayersInitializedException {
                gameManager.startGame(gameManager.getSelectedGame(gameManager.findPlayerByNickname(nickname)), gameManager.findPlayerByNickname(nickname));

    }

    /**
     * Allows a player to exit a game.
     *
     * @param id the ID of the game.
     * @param nickname the nickname of the player.
     * @throws RemoteException if an RMI error occurs.
     * @throws GameAlreadyStartedException if the game has already started.
     */
    public synchronized void exitGame(int id, String nickname) throws GameAlreadyStartedException, RemoteException {
        gameManager.exitGame(gameManager.findGameById(id),gameManager.findPlayerByNickname(nickname));
    }

    /**
     * Checks whether  a player is the host of a game.
     *
     * @param id the ID of the game.
     * @param nickname the nickname of the player.
     * @return true if the player is the host, false otherwise.
     * @throws RemoteException if an RMI error occurs.
     */
    public synchronized boolean isHost(int id, String nickname) throws RemoteException{
        return gameManager.findGameById(id).getHost()==gameManager.findPlayerByNickname(nickname);
    }

    /**
     * Sends a connection signal to the server to indicate the client is still connected.
     *
     * @param nickname the nickname of the client sending the signal.
     */
    public synchronized void sendConnectionSignal(String nickname){
        gameManager.getConnectionController().clientHeartbeat(nickname);
    }

    /**
     * Gets the game ID associated with a player's nickname.
     *
     * @param nickname the nickname of the player.
     * @return the game ID associated with the player's nickname.
     */
    public synchronized int getGameIdFromNickname(String nickname){
        return gameManager.getSelectedGame(gameManager.findPlayerByNickname(nickname)).getId();
    }

    /**
     * Gets the GameNotifier for a specific player.
     *
     * @param nickname the nickname of the player.
     * @return the GameNotifier associated with the player.
     */
    public GameNotifier getGameNotifier(String nickname){
        return gameManager.findGameById(getGameIdFromNickname(nickname)).getGameNotifier();
    }

    /**
     * Sets the client socket for a player to manage heartbeats.
     *
     * @param heartbeatSocket the primary heartbeat socket.
     * @param heartbeatSocket2 the secondary heartbeat socket.
     * @param nickname the nickname of the player.
     */
    public synchronized void setClientSocket(Socket heartbeatSocket, Socket heartbeatSocket2, String nickname){
        gameManager.findPlayerByNickname(nickname).setHeartbeatSocket(heartbeatSocket, heartbeatSocket2);

    }


}
