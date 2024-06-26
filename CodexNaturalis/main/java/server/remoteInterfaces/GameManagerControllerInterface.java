package main.java.server.remoteInterfaces;
import main.java.Exceptions.*;
import main.java.server.model.game.GameManager;
import main.java.server.model.game.GameNotifier;

import java.net.Socket;
import java.rmi.*;


public interface GameManagerControllerInterface extends Remote {

    public void setNickname(String nickname, SkeletonInterface client) throws RemoteException, NicknameAlreadyTakenException, CrashedPlayerReturnException;
    public GameManager getGameManager() throws RemoteException;
    public void send(String msg) throws RemoteException;
   // public String getName() throws RemoteException;
   public void joinGame(int id, String nickname) throws AlreadyJoinedException, GameIsFullException, RemoteException, NoGamesException, GameAlreadyStartedException;
   public String showGames() throws RemoteException, NoGamesException;
    public int createGame(String nickname) throws RemoteException;
    public String showColors(int id) throws RemoteException;
    public void setColor(int id, String nickname, String color) throws RemoteException, PlayerUndefinedException, ColorAlreadyTakenException, BlackColorException;
    public void startGame(String nickname) throws RemoteException, NotTheHostException, NotEnoughPlayersException, NoPlayersInitializedException;
    public void exitGame(int id, String nickname) throws RemoteException, GameAlreadyStartedException;
    public boolean isHost(int id, String nickname) throws RemoteException;
    public void sendConnectionSignal(String nickname)throws RemoteException;
    public int getGameIdFromNickname(String nickname)throws RemoteException;
    public GameNotifier getGameNotifier(String nickname)throws RemoteException;
    public void setClientSocket(Socket heartbeatSocket, Socket heartbeatSocket2, String nickname) throws RemoteException;

}

