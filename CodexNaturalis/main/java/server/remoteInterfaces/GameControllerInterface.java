package main.java.server.remoteInterfaces;

import main.java.Exceptions.NotPlaceableException;
import main.java.Exceptions.PlayerUndefinedException;

import java.rmi.*;

public interface GameControllerInterface extends Remote {
    public void drawCommonCard(String type,int choice , String nickname)throws RemoteException, PlayerUndefinedException;
    public void drawDeckCard(String type , String nickname)throws RemoteException, PlayerUndefinedException;
    /** The idCard is the number of the card in the hand that the player want to place on his PlayableGrid**/
    public void placeCard(int idCArd , String nickname)throws RemoteException, PlayerUndefinedException, NotPlaceableException;
    }


