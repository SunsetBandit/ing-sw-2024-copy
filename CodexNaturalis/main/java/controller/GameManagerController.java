package main.java.controller;

import main.java.model.game.GameManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import main.java.remoteInterfaces.*;


public class GameManagerController extends UnicastRemoteObject implements RemoteGameManagerController {

    private GameManager gameManager;
    public GameManagerController(GameManager gameManager)throws RemoteException{
        this.gameManager=gameManager;
};

    void chooseNickname(String nickname)throws RemoteException{


    }


}
