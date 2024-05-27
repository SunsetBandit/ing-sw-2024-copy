package main.java.server.controller.TCP;

import main.java.Exceptions.*;
import main.java.server.model.game.GameManager;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;


public  class TCPhandler extends Thread {

        private final Socket socket;
        private final ObjectInputStream inputStream;
        private final ObjectOutputStream outputStream;
        private final BufferedReader in;
        private final PrintWriter out;
        private GameManagerControllerTCP server;

        public TCPhandler(Socket connection,GameManagerControllerTCP server){
            this.socket= connection;
            try {
                this.outputStream = new ObjectOutputStream(socket.getOutputStream());
                this.inputStream = new ObjectInputStream(socket.getInputStream());
                this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                this.out = new PrintWriter(socket.getOutputStream(), true);
                this.server=server;

            } catch (IOException e) {
                throw new RuntimeException("Connection with client failed over TCP");
            }
        }
        @Override
        public void run() {
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("TAPPO");
                try {
                   String s = in.readLine();
                    System.out.println(s);
                    switch(s) {
                        case "setNickname":
                            System.out.println("TAPPO22");
                            server.setNickname(in.readLine(), null);
                            break;
                        case "joinGame":
                            server.joinGame(Integer.parseInt(in.readLine()),in.readLine());
                            break;
                        case "createGame":
                            server.createGame(in.readLine());
                            break;
                        case "getGameManager":
                            server.getGameManager();
                            break;
                        case "showGames":
                            server.showGames();
                            break;
                        case "showColors":
                            server.showColors(Integer.parseInt((in.readLine())));
                            break;
                        case "setColor":
                            server.setColor(Integer.parseInt(in.readLine()),in.readLine(),in.readLine());
                            break;
                        case "startGame":
                            server.startGame(in.readLine());
                            break;
                        case "exitGame":
                            server.exitGame(Integer.parseInt(in.readLine()),in.readLine());
                            break;
                        case "isHost":
                            server.isHost(Integer.parseInt(in.readLine()),in.readLine());
                            break;
                        case "sendConnectionSignal":
                            server.sendConnectionSignal(in.readLine());
                            break;
                        case "getGameIdFromNickname":
                            server.getGameIdFromNickname(in.readLine());
                            break;
                        case "getGameState":
                            outputStream.writeObject(server.getGameManager().findPlayerByNickname(in.readLine()).getGameState());
                            break;
                        case "send":
                            server.send(in.readLine());
                            break;
                        default:
                            System.out.println("non valido il comando porcavacca: "+ s);

                    }
                } catch (RuntimeException | IOException | CrashedPlayerReturnException | AlreadyJoinedException |
                         GameAlreadyStartedException | NoGamesException | GameIsFullException |
                         PlayerUndefinedException | ColorAlreadyTakenException | BlackColorException |
                         NotTheHostException | NicknameAlreadyTakenException | NotEnoughPlayersException |
                         NoPlayersInitializedException e) {
                    out.println("EXCEPTION: " + e.getClass().getName());
                }
                out.println("ok");
            }
        }
    }
