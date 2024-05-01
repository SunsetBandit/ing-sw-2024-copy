package main.java.server.remoteInterfaces;
import main.java.Exceptions.NicknameAlreadyTakenException;
import main.java.server.model.game.GameManager;

import java.rmi.*;


public interface GameManagerControllerInterface extends Remote {

    public int setNickname(String nickname) throws RemoteException, NicknameAlreadyTakenException;
    public GameManager getGameManager() throws RemoteException;
 }
