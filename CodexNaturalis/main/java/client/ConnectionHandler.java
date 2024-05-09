package main.java.client;

import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;
import main.java.view.CommandLineInterface;

import java.rmi.RemoteException;
import java.util.Scanner;

public interface ConnectionHandler {

    public void chooseNickname() throws RemoteException;

    public void lobby() throws RemoteException, InterruptedException;

    public void preGame() throws RemoteException, InterruptedException;

    public void firstTurn();

    public void mainGame();

    public void selectColor(CommandLineInterface cli, SkeletonInterface client, String nickname, int id, Scanner s, GameManagerControllerInterface server) throws RemoteException;

}
