package main.java.server.remoteInterfaces;

import java.rmi.*;

public interface GameControllerInterface extends Remote {
    public void drawDeckCard(String type) throws RemoteException;

    public void placeCard(int idCArd)throws RemoteException;

    public void drawCommonCard(String type,int choice);

}
