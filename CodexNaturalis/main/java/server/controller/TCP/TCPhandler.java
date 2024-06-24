package main.java.server.controller.TCP;

import main.java.Exceptions.*;
import main.java.server.model.game.GameManager;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;
import org.w3c.dom.html.HTMLImageElement;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.Date;
import java.util.concurrent.TimeUnit;


public  class TCPhandler extends Thread {

    private Socket connection;
    private GameManagerControllerInterface server;

    public TCPhandler(Socket connection, GameManagerControllerInterface server) {
        this.connection = connection;
        this.server = server;

    }

    @Override

    public  void  run() {

        try (ObjectOutputStream out = new ObjectOutputStream(connection.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(connection.getInputStream())) {

            // Send current date and time to the client
            out.writeObject(new Date());
            out.flush();
            System.out.println("Data sent to client");


            // Read a line of input from the client
            String clientMessage = (String) in.readObject();
            System.out.println("Received from client: " + clientMessage);

            while (!Thread.currentThread().isInterrupted()) {
                try {
                    out.flush();
                     clientMessage = (String) in.readObject();
                    System.out.println("Received from client: " + clientMessage);

                    //IMPORTANT
                    //to manage exception is necessary to ALWAYS outputstream an object, if the method normally doesn't return anything
                    //is necessary to make it return a token "ok".

                    switch(clientMessage) {
                        case "setNickname":
                            System.out.println("dentro set nickname");
                            server.setNickname((String) in.readObject(), null);

                            out.writeObject("ok");

                            break;
                        case "joinGame":
                            server.joinGame((int) in.readObject(),(String) in.readObject());
                            out.writeObject("ok");

                            break;
                        case "createGame":
                           out.writeObject(server.createGame((String) in.readObject()));
                            break;
                        case "getGameManager":
                            server.getGameManager();
                            break;
                        case "showGames":
                            server.showGames();
                            out.writeObject("ok");

                            break;
                        case "showColors":
                            out.writeObject(server.showColors((int) in.readObject()));
                            break;
                        case "setColor":
                            server.setColor((int) in.readObject(),(String) in.readObject(),(String) in.readObject());
                            Player player = server.getGameManager().findPlayerByNickname((String) in.readObject());
                            System.out.println(player);

                            out.writeObject("ok");
                            break;
                        case "startGame":
                            server.startGame((String) in.readObject());
                            out.writeObject("ok");
                            break;
                        case "exitGame":
                            server.exitGame((int)in.readObject(),(String) in.readObject());
                            out.writeObject("ok");
                            break;
                        case "isHost":
                            out.writeObject(server.isHost((int) in.readObject(),(String)in.readObject()));
                            break;
                        case "sendConnectionSignal":
                            server.sendConnectionSignal((String)in.readObject());
                            break;
                        case "getGameIdFromNickname":
                            out.writeObject(server.getGameIdFromNickname((String)in.readObject()));
                            out.flush();
                            break;

                        case "findGameControllerByGameId":
                            out.writeObject(server.getGameManager().findGameControllerByGameId((int)in.readObject()));
                            out.flush();
                            break;

                        case "findPlayerByNickname":
                            out.writeObject(server.getGameManager().findPlayerByNickname(((String)in.readObject())));
                            out.flush();

                            break;
                        case "findGameById":
                            out.writeObject(server.getGameManager().findGameById((int)in.readObject()));
                            out.flush();

                            break;

                        case "isStarted":
                            out.writeObject(server.getGameManager().findGameById((int)in.readObject()).isStarted());
                            out.flush();

                            break;
                        case "getGameState":
                            out.writeObject(server.getGameManager().findPlayerByNickname((String) in.readObject()).getGameState());
                            out.flush();
                            break;
                        case "send":
                            server.send((String) in.readObject());
                            break;
                        case "drawLobby":
                            System.out.println("dentro drawLobby");
                            GameManager gameManager= server.getGameManager();
                            gameManager.setCancelledGames(100); //test
                            out.writeObject(gameManager);
                            //if (!server.getGameManager().getGames().isEmpty()) System.out.println(server.getGameManager().getGames());

                            out.flush();
                            break;
                        default:
                            System.out.println("non valido il comando porcavacca: "+ clientMessage);


                    }
                } catch (RuntimeException | IOException | CrashedPlayerReturnException | AlreadyJoinedException |
                         GameAlreadyStartedException | NoGamesException | GameIsFullException |
                         PlayerUndefinedException | ColorAlreadyTakenException | BlackColorException |
                         NotTheHostException | NicknameAlreadyTakenException | NotEnoughPlayersException |
                         NoPlayersInitializedException e) {
                    System.out.println("sent exception to client: " + e.getMessage());
                    out.writeObject(e);
                    out.flush();
                }
            }


        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                connection.close();
            } catch (IOException e) {
                System.err.println("Failed to close connection: " + e.getMessage());
            }
        }
    }
}


//        }
//    }
