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

//todo sincronizzato tutto acdc, se bugga togliere
public class GameManagerController extends UnicastRemoteObject implements Serializable, GameManagerControllerInterface {


    public  GameManager gameManager;
    //

    public GameManagerController()throws RemoteException{
        this.gameManager= new GameManager();
    }

    public synchronized void setNickname(String nickname, SkeletonInterface client) throws RemoteException, NicknameAlreadyTakenException, CrashedPlayerReturnException {
        try {
            gameManager.setNickname(nickname, client);

        } catch (NicknameAlreadyTakenException e) {
            throw new NicknameAlreadyTakenException("Username already taken.");
        }
    }


    public synchronized void send(String s) throws RemoteException{
        System.out.println(s);
    }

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

    public synchronized int createGame(String nickname) throws RemoteException {

       return gameManager.createGame(nickname);
    }



    //getter
    public synchronized GameManager getGameManager() throws RemoteException {
        return gameManager;
    }

    public synchronized String showGames() throws NoGamesException {
       try{
           return gameManager.getGames().toString();
       } catch (NoGamesException e){
           throw new NoGamesException("there are no available games");
       }
    }

    public synchronized String showColors(int id) throws RemoteException
    {
        return gameManager.findGameById(id).getAvailableColors().toString();
    }

    public synchronized void setColor(int id, String nickname, String color) throws RemoteException, ColorAlreadyTakenException, BlackColorException, PlayerUndefinedException {
        gameManager.findGameById(id).setColorOfAPlayer(gameManager.findPlayerByNickname(nickname), Color.getColorByAbbreviation(color));
    }

    public synchronized void startGame(String nickname) throws RemoteException, NotTheHostException, NotEnoughPlayersException, NoPlayersInitializedException {
                gameManager.startGame(gameManager.getSelectedGame(gameManager.findPlayerByNickname(nickname)), gameManager.findPlayerByNickname(nickname));

    }

    public synchronized void exitGame(int id, String nickname) throws GameAlreadyStartedException, RemoteException {
        gameManager.exitGame(gameManager.findGameById(id),gameManager.findPlayerByNickname(nickname));
    }

    public synchronized boolean isHost(int id, String nickname) throws RemoteException{
        return gameManager.findGameById(id).getHost()==gameManager.findPlayerByNickname(nickname);
    }

    public synchronized void sendConnectionSignal(String nickname){
        gameManager.getConnectionController().clientHeartbeat(nickname);
    }

    public synchronized int getGameIdFromNickname(String nickname){
        return gameManager.getSelectedGame(gameManager.findPlayerByNickname(nickname)).getId();
    }

    public GameNotifier getGameNotifier(String nickname){
        return gameManager.findGameById(getGameIdFromNickname(nickname)).getGameNotifier();
    }
    public synchronized void setClientSocket(Socket heartbeatSocket, Socket heartbeatSocket2, String nickname){
        gameManager.findPlayerByNickname(nickname).setHeartbeatSocket(heartbeatSocket, heartbeatSocket2);

    }


}
