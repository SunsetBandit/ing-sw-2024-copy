package main.java.server.remoteInterfaces;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.player.Player;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.rmi.*;

public interface SkeletonInterface extends Remote, Serializable {

    public void sendConnectionSignal(String nickname) throws RemoteException;

    public void send(String s) throws RemoteException;

    public void drawStartScreen(int screen)throws RemoteException;


    /** Methods for drawing the lobby*/
    public void drawLobby(GameManager gameManager, int screen)throws RemoteException;
    public void drawChat(File file) throws IOException, RemoteException;

    /** Methods for drawing the main gameplay*/
    public void drawPlayingScreen(Player player, Game game)throws RemoteException;


    public void drawCommonArea(Game game, Player player)throws RemoteException;



    public void drawFinalScreen(Game game)throws RemoteException;
    public boolean isTurnFlag()throws RemoteException;

    public boolean isDrawFlag() throws RemoteException;

    public boolean isPlaceFlag()throws RemoteException;

    public void setTurnFlag(boolean turnFlag)throws RemoteException;

    public void setDrawFlag(boolean drawFlag)throws RemoteException;

    public void setPlaceFlag(boolean placeFlag)throws RemoteException;

    public void freeze(int timeout) throws RemoteException, InterruptedException;

    public void messageToChat(String message)throws RemoteException, IOException;

    public void refreshChat() throws RemoteException;



   //public void clear() throws IOException, InterruptedException, RemoteException;



}
