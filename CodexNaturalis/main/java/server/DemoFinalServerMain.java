package main.java.server;
import main.java.server.controller.HeartbeatSocket;
import main.java.server.controller.RMI.GameManagerController;
import main.java.server.controller.TCP.TCPhandler;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DemoFinalServerMain {
    public static void main(String[] args) {
        String workingDirectory = System.getProperty("user.dir");
        System.out.println("Working Directory: " + workingDirectory);

        GameManagerControllerInterface server;
        try {
            server = new GameManagerController();
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("GameManager", server);
            Naming.rebind("GameManager", server);
            System.out.println("Server RMI Object is ready!");
        } catch (RemoteException e) {
            throw new RuntimeException("Failed to create GameManagerControllerRMI", e);
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }


        try (ServerSocket dataListener = new ServerSocket(5090);
             ServerSocket heartbeatListener = new ServerSocket(5091)) {

            System.out.println("Server TCP is ready!");

            ExecutorService executor = Executors.newCachedThreadPool();

            // Accept connections for heartbeat communication
            executor.execute(() -> {
                try {
                    while (true) {
                        Socket connection = heartbeatListener.accept();
                        executor.execute(new HeartbeatSocket(connection , server));
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });

            // Accept connections for data communication
         //  executor.execute(() -> {
                while (true) {
                    try {
                        Socket connection = dataListener.accept();
                        System.out.println("Connection accepted");

                        // Create a new thread for each client connection
                        TCPhandler task = new TCPhandler(connection, server);
                        new Thread(task).start();

                    } catch (IOException e) {
                        System.err.println("I/O error: " + e.getMessage());
                    }
                }//todo decidere se il try va dentro

         //   });



        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}

