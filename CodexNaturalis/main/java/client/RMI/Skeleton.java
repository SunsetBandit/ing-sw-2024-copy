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

/**
 * The Skeleton class implements the SkeletonInterface and is responsible for
 * handling client-side operations, interacting with the server, and updating the user interface.
 */
public class Skeleton extends UnicastRemoteObject implements SkeletonInterface, Serializable {

    /**
     * The ConnectionSignal class is a thread that sends connection signals to the server
     * at regular intervals to maintain the connection active.
     */
    private  class ConnectionSignal extends Thread {

        private String nickname;

        /**
         * Constructor for ConnectionSignal.
         *
         * @param nickname the player's nickname
         */
        public ConnectionSignal(String nickname){
            this.nickname= nickname;
        }
        @Override
        public void run() {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    server.sendConnectionSignal(nickname);
                    Thread.sleep(2000);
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

    /**
     * Constructor for Skeleton.
     *
     * @param server the GameManagerControllerInterface server
     * @throws RemoteException if an RMI error occurs
     */
    public Skeleton(GameManagerControllerInterface server)throws RemoteException {
        this.server = server;
    }

    /**
     * Appends a message to the system-chat file.
     *
     * @param message the message to add to the chat
     * @throws RemoteException if an RMI error occurs
     */
    public void messageToChat(String message)throws RemoteException{
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CHAT_FILE, true))) {
            writer.write(message);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    /**
     * Refreshes the chat by fetching the latest chat file from the server.
     *
     * @throws RemoteException if an RMI error occurs
     */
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

    /**
     * Starts sending connection signals to the server.
     *
     * @param nickname the player's nickname
     */
    public void sendConnectionSignal(String nickname){
        this.nickname= nickname;
        ConnectionSignal task = new ConnectionSignal(nickname);
        task.start();
    }

    /**
     * Freezes the client for a specified timeout.
     * DEPRECATED
     *
     * @param timeout the duration to freeze in seconds
     * @throws RemoteException if an RMI error occurs
     * @throws InterruptedException if the thread is interrupted
     */
    public void freeze(int timeout) throws RemoteException, InterruptedException {
        TimeUnit.SECONDS.sleep(timeout);
    }

    /**
     * Sends a message to the chat and prints it to the console.
     *
     * @param s the message to send
     * @throws RemoteException if an RMI error occurs
     */
    public void send(String s)throws RemoteException{//todo pensare comando per stampa gui
            System.out.println(s);
            messageToChat(s);
    }

    /**
     * Draws the start screen.
     *
     * @param screen the screen number to draw
     * @throws RemoteException if an RMI error occurs
     */
    public void drawStartScreen(int screen)throws RemoteException{
        commandLineInterface.clear();
        commandLineInterface.drawStartScreen(7);
    }


    /**
     * Draws the lobby screen.
     *
     * @param gameManager the game manager
     * @param screen      the screen number to draw
     * @throws RemoteException if an RMI error occurs
     */
    public void drawLobby(GameManager gameManager, int screen)throws RemoteException{
        commandLineInterface.clear();
        commandLineInterface.drawLobby(gameManager, 7 );
    }

    /**
     * Draws the chat screen.
     *
     * @param file the chat file
     * @throws IOException     if an I/O error occurs
     * @throws RemoteException if an RMI error occurs
     */
    public void drawChat(File file) throws IOException, RemoteException{
        commandLineInterface.clear();
        commandLineInterface.drawChat(file);
    }

    /**
     * Draws the main gameplay screen.
     *
     * @param player the player
     * @param game   the game
     * @throws RemoteException if an RMI error occurs
     */

    public void drawPlayingScreen(Player player, Game game)throws RemoteException{
 //       Thread thread = new Thread(() -> {
            commandLineInterface.clear();
            commandLineInterface.drawPlayingScreen(player, game);
  //      });
   //     thread.start();
    }


    /**
     * Draws the common area screen.
     *
     * @param game   the game
     * @param player the player
     * @throws RemoteException if an RMI error occurs
     */
    public void drawCommonArea(Game game, Player player)throws RemoteException{
        commandLineInterface.clear();
        commandLineInterface.drawCommonArea(game, player);
    }

    /**
     * Draws the final screen.
     *
     * @param game the game
     * @throws RemoteException if an RMI error occurs
     */

    public void drawFinalScreen(Game game)throws RemoteException{
        commandLineInterface.clear();
       commandLineInterface.drawFinalScreen(game);
    }

    /**
     * Gets the turn flag.
     *
     * @return true if it's the player's turn, false otherwise
     */
    public boolean isTurnFlag() {
        return turnFlag;
    }

    /**
     * Gets the draw flag.
     *
     * @return true if the player can draw, false otherwise
     */
    public boolean isDrawFlag() {
        return drawFlag;
    }

    /**
     * Gets the place flag.
     *
     * @return true if the player can place, false otherwise
     */
    public boolean isPlaceFlag() {
        return placeFlag;
    }

    /**
     * Sets the turn flag.
     *
     * @param turnFlag the new turn flag value
     */
    public void setTurnFlag(boolean turnFlag) {
        this.turnFlag = turnFlag;
    }

    /**
     * Sets the draw flag.
     *
     * @param drawFlag the new draw flag value
     */
    public void setDrawFlag(boolean drawFlag) {
        this.drawFlag = drawFlag;
    }
    /**
     * Sets the place flag.
     *
     * @param placeFlag the new place flag value
     */
    public void setPlaceFlag(boolean placeFlag) {
        this.placeFlag = placeFlag;
    }
}
