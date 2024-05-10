package main.java.server.remoteInterfaces;

import main.java.view.CommandLineInterface;

import java.rmi.RemoteException;
import java.util.Scanner;

public interface Connection {

    public void chooseNickname() throws RemoteException;

    public void lobby() throws RemoteException, InterruptedException;

    public void preGame() throws RemoteException, InterruptedException;

    public void firstTurn();

    public void mainGame();

    public void selectColor(CommandLineInterface cli, SkeletonInterface client, String nickname, int id, Scanner s, GameManagerControllerInterface server) throws RemoteException;

    public void connect();

    public void disconnect();
}
