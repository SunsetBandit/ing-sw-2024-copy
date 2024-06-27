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
public class SkeletonTCP extends UnicastRemoteObject implements SkeletonInterface, Serializable {

    private  class ConnectionSignal extends Thread {

        private String nickname;
        private Socket heartbeatSocket;



        public ConnectionSignal(String nickname, Socket heartbeatSocket){
            this.nickname= nickname;
            this.heartbeatSocket= heartbeatSocket;
        }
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

    private  class PrintManager extends Thread {

        private String nickname;
        private Socket heartbeatSocket;
        private Socket heartbeatSocket2;


        public PrintManager(String nickname, Socket heartbeatSocket, Socket heartbeatSocket2) {
            this.nickname = nickname;
            this.heartbeatSocket = heartbeatSocket;
            this.heartbeatSocket2=heartbeatSocket2;
        }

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
                               // System.out.println("non valido il comando porcavacca: " + clientMessage);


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

    public SkeletonTCP(Socket heartbeatSocket, Socket heartbeatSocket2)throws RemoteException {
        this.heartbeatSocket = heartbeatSocket;
        this.heartbeatSocket2= heartbeatSocket2;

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

    }

    public void sendConnectionSignal(String nickname){
        this.nickname=nickname;
        ConnectionSignal task = new ConnectionSignal(nickname, heartbeatSocket);
        task.start();
        PrintManager task2 = new PrintManager(nickname, heartbeatSocket, heartbeatSocket2);
        task2.start();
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
