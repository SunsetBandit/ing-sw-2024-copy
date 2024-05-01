package main.java.server.controller;

import main.java.Exceptions.NicknameAlreadyTakenException;
import main.java.server.model.game.GameManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.*;


public class GameManagerController extends UnicastRemoteObject implements GameManagerControllerInterface {

    private  GameManager gameManager;

    public GameManagerController()throws RemoteException{
        this.gameManager= new GameManager();
    }

    public int setNickname(String nickname) throws RemoteException, NicknameAlreadyTakenException {

        try {
            gameManager.setNickname(nickname);
            return gameManager.getAllPlayers().size() - 1;

        } catch (NicknameAlreadyTakenException e) {
            System.out.println(e.getMessage());
        }
        return -1;
    }




    //getter
    public GameManager getGameManager() throws RemoteException {
        return gameManager;
    }

}
