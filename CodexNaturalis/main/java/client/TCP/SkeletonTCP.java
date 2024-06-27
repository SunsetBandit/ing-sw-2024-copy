package main.java.client.TCP;

import main.java.Exceptions.*;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;
import main.java.view.CommandLineInterface;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Date;
import java.util.concurrent.TimeUnit;

//todo aggiungere sistema di semafori per thread, serve?

/**
 * This class represents a TCP-based client-side skeleton for handling communication with a server.
 * It implements SkeletonInterface for remote communication and Serializable for object serialization.
 */

public class SkeletonTCP extends UnicastRemoteObject implements SkeletonInterface, Serializable {

    /**
     * Thread used for sending heartbeat signals to the server at regular intervals.
     * This helps in maintaining the connection and informing the server about client's availability.
     */
    private  class ConnectionSignal extends Thread {

        private String nickname;

        private Socket heartbeatSocket;

        /**
         * Constructor to initialize the ConnectionSignal thread with the client's nickname and heartbeat socket.
         * @param nickname        The nickname of the client.
         * @param heartbeatSocket The socket used for sending heartbeat signals.
         */

        public ConnectionSignal(String nickname, Socket heartbeatSocket){
            this.nickname= nickname;
            this.heartbeatSocket= heartbeatSocket;
        }

        /**
         * The run method of the thread.
         * Sends the client's nickname to the server at regular intervals to indicate client's presence.
         * Handles interruptions and exceptions related to I/O operations.
         */

        @Override
        public void run() {

                try (ObjectOutputStream out = new ObjectOutputStream(heartbeatSocket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(heartbeatSocket.getInputStream())) {
                    while (!Thread.currentThread().isInterrupted()) {
                       // System.out.println("messaggio inviato");
                        out.writeObject(nickname);
                        out.flush();
                        Thread.sleep(6000); // 3 secondi in millisecondi

                    }
                }catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                } catch (IOException e) {
                    Thread.currentThread().interrupt();
                   // throw new RuntimeException(e); //todo commentare
                }
        }
    }

    /**
     * Thread used for managing incoming messages from the server and sending responses.
     * Handles various commands received from the server and performs corresponding actions.
     */
    private  class PrintManager extends Thread {

        private String nickname;

        private Socket heartbeatSocket;

        private Socket heartbeatSocket2;

        /**
         * Constructor to initialize the PrintManager thread with client's nickname and sockets for input and output.
         * @param nickname         The nickname of the client.
         * @param heartbeatSocket  The socket used for receiving messages from the server.
         * @param heartbeatSocket2 The socket used for sending responses to the server.
         */

        public PrintManager(String nickname, Socket heartbeatSocket, Socket heartbeatSocket2) {
            this.nickname = nickname;
            this.heartbeatSocket = heartbeatSocket;
            this.heartbeatSocket2=heartbeatSocket2;
        }

        /**
         * The run method of the thread.
         * Handles incoming messages from the server, processes commands, and sends appropriate responses.
         * Manages exceptions and interruptions during the execution.
         */
        @Override
        public void run() {

            try (ObjectInputStream in = new ObjectInputStream(heartbeatSocket.getInputStream());
                 ObjectOutputStream out = new ObjectOutputStream(heartbeatSocket2.getOutputStream())) {


                while (!Thread.currentThread().isInterrupted()) {
                    try {

                        String clientMessage = (String) in.readObject();
                       // System.out.println("Received from server: " + clientMessage);

                        //IMPORTANT
                        //to manage exception is necessary to ALWAYS outputstream an object, if the method normally doesn't return anything
                        //is necessary to make it return a token "ok".

                        switch (clientMessage) {
//                            case "drawlobby":
//                                ClientMainSocket.drawLobby();
//                                break;
//                              case "drawPlayingScreen":
//                                ClientMainSocket.drawPlayingScreen();
//                                break;
                            case "setTurnFlag":
                                turnFlag = (boolean) in.readObject();
                                break;
                            case "setPlaceFlag":
                                placeFlag = (boolean) in.readObject();
                                break;
                            case "setDrawFlag":
                                drawFlag = (boolean) in.readObject();
                                break;
                            case "send":
                                send((String) in.readObject());
                                break;
                            case "freeze":
                                freeze((int)in.readObject());
                                break;
                            case "drawFinalScreen":
                                drawFinalScreen((Game)in.readObject());
                                break;
                            case "isTurnFlag":
                                out.writeObject(turnFlag);
                                out.flush();
                                break;
                            case "isPlaceFlag":
                                out.writeObject(placeFlag);
                                out.flush();
                                break;
                            case "isDrawFlag":
                                out.writeObject(drawFlag);
                                out.flush();
                                break;
                            case "refreshChat":
                                byte[] fileData= ((byte[]) in.readObject());
                                try (FileOutputStream fos = new FileOutputStream("main/resources/chat")) {
                                    fos.write(fileData);
                                } catch (FileNotFoundException e) {
                                    throw new RuntimeException(e);
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }


                            default:

                        }

                    } catch (ClassNotFoundException e) {
                        throw new RuntimeException(e);
                    } catch (Exception e) {
                        Thread.currentThread().interrupt();
                     //   throw new RuntimeException(e); //todo commentare
                    }
                }
                } catch(RemoteException e){
                    throw new RuntimeException(e);
                } catch(IOException e){
                Thread.currentThread().interrupt();
                    throw new RuntimeException(e);

                }

            }

    }

    private String nickname;

    private Socket heartbeatSocket;

    private Socket heartbeatSocket2;

    GameManagerControllerInterface server;

    CommandLineInterface commandLineInterface = new CommandLineInterface();

    private boolean turnFlag = false;

    private boolean drawFlag= false;

    private boolean placeFlag= false;

    String CHAT_FILE = "main/resources/systemchat/";

    /**
     * Constructs a new instance of SkeletonTCP with the provided heartbeat sockets.
     * This class serves as a server-side skeleton implementation using TCP sockets
     * for communication with clients.
     * @param heartbeatSocket  The socket used for receiving heartbeat signals from clients.
     * @param heartbeatSocket2 The socket used for sending responses and data to clients.
     * @throws RemoteException If an error related to remote communication occurs.
     */

    public SkeletonTCP(Socket heartbeatSocket, Socket heartbeatSocket2)throws RemoteException {
        this.heartbeatSocket = heartbeatSocket;
        this.heartbeatSocket2= heartbeatSocket2;

    }

    /**
     * Appends the specified message to the chat file.
     * @param message The message to append to the chat file.
     * @throws RemoteException If an error related to remote communication occurs.
     */
    public void messageToChat(String message)throws RemoteException{
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CHAT_FILE, true))) {
            writer.write(message);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public void refreshChat()throws RemoteException {

    }

    /**
     * Initiates a connection signal by starting background threads for heartbeat communication.
     * @param nickname The nickname associated with the connection signal.
     */
    public void sendConnectionSignal(String nickname){
        this.nickname=nickname;
        ConnectionSignal task = new ConnectionSignal(nickname, heartbeatSocket);
        task.start();
        PrintManager task2 = new PrintManager(nickname, heartbeatSocket, heartbeatSocket2);
        task2.start();
    }

    /**
     * Pauses the current thread for the specified timeout duration.
     * @param timeout The duration in seconds for which to pause the thread.
     * @throws RemoteException If an error related to remote communication occurs.
     * @throws InterruptedException If the thread is interrupted while sleeping.
     */
    public void freeze(int timeout) throws RemoteException, InterruptedException {
        TimeUnit.SECONDS.sleep(timeout);
    }

    /**
     * Sends a message to the client interface and appends it to the chat log.
     * @param s The message to send.
     * @throws RemoteException If an error related to remote communication occurs.
     */
    public void send(String s)throws RemoteException{//todo pensare comando per stampa gui
            System.out.println(s);
            messageToChat(s);
    }

    /**
     * Clears the command line interface and draws the start screen with the specified screen number.
     * @param screen The screen number to draw (not currently used in the implementation).
     * @throws RemoteException If an error related to remote communication occurs.
     */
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

    /**
     * Draws the main gameplay screen for a specific player and game.
     * @param player The player whose screen is being drawn.
     * @param game The game context in which the player is participating.
     * @throws RemoteException If an error related to remote communication occurs.
     */
    public void drawPlayingScreen(Player player, Game game)throws RemoteException{
 //       Thread thread = new Thread(() -> {
            commandLineInterface.clear();
            commandLineInterface.drawPlayingScreen(player, game);
  //      });
   //     thread.start();
    }

    /**
     * Draws the common area of the game for a specific player.
     * @param game The game context in which the player is participating.
     * @param player The player whose common area is being drawn.
     * @throws RemoteException If an error related to remote communication occurs.
     */
    public void drawCommonArea(Game game, Player player)throws RemoteException{
        commandLineInterface.clear();
        commandLineInterface.drawCommonArea(game, player);
    }

    /**
     * Draws the final screen of the game after it has concluded.
     * @param game The game context that has concluded.
     * @throws RemoteException If an error related to remote communication occurs.
     */
    public void drawFinalScreen(Game game)throws RemoteException{
        commandLineInterface.clear();
       commandLineInterface.drawFinalScreen(game);
    }

    /**
     * Getters and Setters
     * */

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
