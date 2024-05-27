package main.java.server;

import main.java.Exceptions.NoGamesException;
import main.java.server.controller.RMI.GameManagerController;
import main.java.server.controller.TCP.GameManagerControllerTCP;
import main.java.server.controller.TCP.TCPhandler;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.Connection;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class DemoSocketServerMain {
    public static void main(String[] args) {

        String workingDirectory = System.getProperty("user.dir");
        System.out.println("Working Directory: " + workingDirectory);
        GameManagerControllerTCP server = null;
        try {
            server = new GameManagerControllerTCP();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
        try (ServerSocket listener = new ServerSocket(5090);){

            System.out.println("Server is ready!");
            while (true) {
                try {
                    Socket connection = listener.accept();
                    System.out.println("start wait");

                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    PrintWriter out = new PrintWriter(connection.getOutputStream(), true);
                    out.println(new Date().toString());
                    //out.println("Hello client, I'm the server!");

                    System.out.println("Data sent");
                    //TCPhandler task = new TCPhandler(connection, server);
                    //task.start();

                    TimeUnit.SECONDS.sleep(10);
                    System.out.println(in.readLine());





                } catch (IOException e) {
                    break;
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        } catch (IOException e) {

        }
    }


}

