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
    private static volatile boolean running = true;

    public static void main(String[] args) {
        String workingDirectory = System.getProperty("user.dir");
        System.out.println("Working Directory: " + workingDirectory);

        // Initialize RMI
        GameManagerControllerInterface server;
        try {
            server = new GameManagerController();
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("GameManager", server);
            Naming.rebind("GameManager", server);
            System.out.println("Server RMI Object is ready!");
        } catch (RemoteException | MalformedURLException e) {
            throw new RuntimeException("Failed to create GameManagerControllerRMI", e);
        }

        ExecutorService executor = Executors.newCachedThreadPool();

        // Heartbeat communication server
        new Thread(() -> {
            try (ServerSocket heartbeatListener = new ServerSocket(5091);
                 ServerSocket heartbeatListener2 = new ServerSocket(5092)) {
                System.out.println("Server TCP for Heartbeat 1 e 2 is ready!");

                while (running) {
                    try {
                        Socket connection = heartbeatListener.accept();
                        Socket connection2 = heartbeatListener2.accept();
                        executor.execute(new HeartbeatSocket(connection, connection2, server));
                    } catch (IOException e) {
                        if (running) {
                            e.printStackTrace();
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Failed to start Heartbeat TCP server: " + e.getMessage());
            }
        }).start();

        // Data communication server
        new Thread(() -> {
            try (ServerSocket dataListener = new ServerSocket(5090)) {
                System.out.println("Server TCP for Data Communication is ready!");

                while (running) {
                    try {
                        Socket clientSocket = dataListener.accept();
                        System.out.println("Connection accepted");

                        // Create a new thread for each client connection
                        TCPhandler task = new TCPhandler(clientSocket, server);
                        new Thread(task).start();
                    } catch (IOException e) {
                        if (running) {
                            e.printStackTrace();
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Failed to start Data Communication TCP server: " + e.getMessage());
            }
        }).start();

      //   Shutdown hook to ensure the executor is properly terminated
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            running = false;
            executor.shutdown();
            try {
                if (!executor.awaitTermination(60, java.util.concurrent.TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                    if (!executor.awaitTermination(60, java.util.concurrent.TimeUnit.SECONDS)) {
                        System.err.println("Executor did not terminate");
                    }
                }
            } catch (InterruptedException ie) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }));
    }
}
