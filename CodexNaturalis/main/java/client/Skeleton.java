package main.java.client;

import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.SkeletonInterface;
import main.java.view.CommandLineInterface;

import java.io.File;
import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.TimeUnit;

//todo aggiungere sistema di semafori per thread
public class Skeleton extends UnicastRemoteObject implements SkeletonInterface  {

    CommandLineInterface commandLineInterface = new CommandLineInterface();
    private boolean turnFlag = false;
    private boolean drawFlag= false;
    private boolean placeFlag= false;
    public Skeleton()throws RemoteException {

    }

    public void freeze(int timeout) throws RemoteException, InterruptedException {
        TimeUnit.SECONDS.sleep(timeout);
    }
    public void send(String s)throws RemoteException{
            System.out.println(s);
    }

    public void drawStartScreen(int screen)throws RemoteException{
        commandLineInterface.clear();
        commandLineInterface.drawStartScreen(7);
    }


    /** Methods for drawing the lobby*/
    public void drawLobby(GameManager gameManager, int screen)throws RemoteException{
        commandLineInterface.clear();
        commandLineInterface.drawLobby(gameManager, 7 );
    }
    public void drawChat(File file) throws IOException, RemoteException{
        commandLineInterface.clear();
        commandLineInterface.drawChat(file);
    }

    /** Methods for drawing the main gameplay*/
    public void drawPlayingScreen(Player player, Game game)throws RemoteException{
 //       Thread thread = new Thread(() -> {
            commandLineInterface.clear();
            commandLineInterface.drawPlayingScreen(player, game);
  //      });
   //     thread.start();
    }



    public void drawCommonArea(Game game, Player player)throws RemoteException{
        commandLineInterface.clear();
        commandLineInterface.drawCommonArea(game, player);
    }



    public void drawFinalScreen(Game game)throws RemoteException{
        commandLineInterface.clear();
       commandLineInterface.drawFinalScreen(game);
    }

    public boolean isTurnFlag() {
        return turnFlag;
    }

    public boolean isDrawFlag() {
        return drawFlag;
    }

    public boolean isPlaceFlag() {
        return placeFlag;
    }

    public void setTurnFlag(boolean turnFlag) {
        this.turnFlag = turnFlag;
    }

    public void setDrawFlag(boolean drawFlag) {
        this.drawFlag = drawFlag;
    }

    public void setPlaceFlag(boolean placeFlag) {
        this.placeFlag = placeFlag;
    }
}
