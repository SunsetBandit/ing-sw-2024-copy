package main.java.remoteInterfaces;

import java.rmi.*;

public interface RemoteGameController extends Remote {
    public void drawDeckCard(String type) throws RemoteException;

    public void placeCard(int idCArd)throws RemoteException;

    public void drawCommonCard(String type,int choice);


}
