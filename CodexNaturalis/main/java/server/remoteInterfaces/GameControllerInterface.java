package main.java.server.remoteInterfaces;

import main.java.Exceptions.DeckIsFinishedException;
import main.java.Exceptions.GoldCostException;
import main.java.Exceptions.NotPlaceableException;
import main.java.Exceptions.PlayerUndefinedException;
import main.java.server.model.player.Player;

import java.rmi.*;

public interface GameControllerInterface extends Remote {
    public void drawCommonCard(String type,int choice , String nickname) throws RemoteException, PlayerUndefinedException, InterruptedException;
    public void drawDeckCard(String type , String nickname) throws RemoteException, PlayerUndefinedException, InterruptedException, DeckIsFinishedException;
    /** The idCard is the number of the card in the hand that the player want to place on his PlayableGrid**/
    public void placeCard(int idCard, String nickname, boolean side, Integer X, Integer Y) throws RemoteException, PlayerUndefinedException, NotPlaceableException, GoldCostException, InterruptedException;

    public void chooseObjective(int idCard, String nickname) throws RemoteException, PlayerUndefinedException;

    public void drawStartingHand(String nickname) throws RemoteException, PlayerUndefinedException, InterruptedException, DeckIsFinishedException;

    public void  placeStarterCard(int idCard, String nickname, boolean side) throws RemoteException, PlayerUndefinedException, NotPlaceableException;

    public void flipCard(String nickname, int cardId) throws RemoteException, PlayerUndefinedException;

    public void createChatFile()throws RemoteException;

    public void deleteChatFile()throws RemoteException;

    public void messageToChat(String message , String nickname)throws RemoteException;

    public byte[] getFile(String nickname) throws RemoteException;

    public void refreshchatTCP(Player p)throws RemoteException;
}