package main.java.client.RMI;

import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;
import main.java.view.CommandLineInterface;

import java.io.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.TimeUnit;

//todo aggiungere sistema di semafori per thread, serve?
public class Skeleton extends UnicastRemoteObject implements SkeletonInterface, Serializable {

    private  class ConnectionSignal extends Thread {

        private String nickname;


        public ConnectionSignal(String nickname){
            this.nickname= nickname;
        }
        @Override
        public void run() {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    server.sendConnectionSignal(nickname);
                   // System.out.println("Azione eseguita ogni dieci secondi");

                    // Attendi per dieci secondi
                    Thread.sleep(2000); // 3 secondi in millisecondi
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    GameManagerControllerInterface server;
    CommandLineInterface commandLineInterface = new CommandLineInterface();
    private boolean turnFlag = false;
    private boolean drawFlag= false;
    private boolean placeFlag= false;
    String CHAT_FILE = "main/resources/systemchat";
    private String nickname;

    public Skeleton(GameManagerControllerInterface server)throws RemoteException {
        this.server = server;
    }

    public void messageToChat(String message)throws RemoteException{
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CHAT_FILE, true))) {
            writer.write(message);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public void refreshChat()throws RemoteException {

        GameControllerInterface gameController = server.getGameManager().findGameControllerByGameId(server.getGameIdFromNickname(nickname));

        byte[] fileData = gameController.getFile(nickname);
        try (FileOutputStream fos = new FileOutputStream("main/resources/chat")) {
            fos.write(fileData);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendConnectionSignal(String nickname){
        this.nickname= nickname;
        ConnectionSignal task = new ConnectionSignal(nickname);
        task.start();
    }

    public void freeze(int timeout) throws RemoteException, InterruptedException {
        TimeUnit.SECONDS.sleep(timeout);
    }
    public void send(String s)throws RemoteException{//todo pensare comando per stampa gui
            System.out.println(s);
            messageToChat(s);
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
