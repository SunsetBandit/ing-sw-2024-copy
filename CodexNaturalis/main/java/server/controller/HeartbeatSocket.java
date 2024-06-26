package main.java.server.controller;

import main.java.server.remoteInterfaces.GameManagerControllerInterface;

import java.io.*;
import java.net.Socket;

public class HeartbeatSocket implements Runnable {
    private Socket heartbeatSocket;
    private Socket heartbeatSocket2;
    private GameManagerControllerInterface server;

    public HeartbeatSocket(Socket heartbeatSocket, Socket heartbeatSocket2, GameManagerControllerInterface server ) {
        this.heartbeatSocket = heartbeatSocket;
        this.heartbeatSocket2= heartbeatSocket2;
        this.server = server;
    }

    @Override
    public void run() {
        try (ObjectOutputStream out = new ObjectOutputStream(heartbeatSocket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(heartbeatSocket.getInputStream())) {
            String message;

            //first time it gets a ping from the client it saves the socket where to send system messages
            message = (String)in.readObject();
            server.setClientSocket(heartbeatSocket, heartbeatSocket2, message);
           // System.out.println("saving socket port");
            //player col socket saved

            while (true) {
                message = (String)in.readObject();
                    server.sendConnectionSignal(message);
               // System.out.println("Heartbeat received and responded");

            }

        } catch (IOException e) {
            Thread.currentThread().interrupt();
            //e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                heartbeatSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}