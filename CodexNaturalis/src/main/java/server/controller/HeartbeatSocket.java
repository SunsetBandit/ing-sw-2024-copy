package main.java.server.controller;

import main.java.server.remoteInterfaces.GameManagerControllerInterface;

import java.io.*;
import java.net.Socket;
/**
 * The HeartbeatSocket class handles the I/O of heartbeat signals between the TCP clients and the server.
 * It runs in a separate thread to continuously listen for heartbeat messages from the client.
 */
public class HeartbeatSocket implements Runnable {
    /**
     * The first heartbeat socket
     * */
    private Socket heartbeatSocket;
    /**
     * The second heartbeat socket
     * */
    private Socket heartbeatSocket2;
    /**
     * The server associated
     * */
    private GameManagerControllerInterface server;

    /**
     * Constructs a HeartbeatSocket object.
     *
     * @param heartbeatSocket the socket for receiving heartbeat messages and sending to the client commands from the server
     * @param heartbeatSocket2 the secondary socket used for sending messages from the client to the server
     * @param server the server interface for handling game management operations
     */
    public HeartbeatSocket(Socket heartbeatSocket, Socket heartbeatSocket2, GameManagerControllerInterface server ) {
        this.heartbeatSocket = heartbeatSocket;
        this.heartbeatSocket2= heartbeatSocket2;
        this.server = server;
    }

    /**
     * Listens for heartbeat messages from the client and responds accordingly.
     * sending a ping message to the class Heartbeat.
     * Saves the sockets for system messages into the Player upon the first received ping.
     */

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