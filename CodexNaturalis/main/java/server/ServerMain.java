package main.java.server;

import main.java.Exceptions.NoGamesException;
import main.java.server.controller.GameManagerController;
import main.java.server.model.player.Player;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class ServerMain {

    private int port;

    private String hostName;

    private int rmiPortNumber;

    private GameManagerController gameManagerController;

    public ServerMain(String hostName, int port, int rmiPortNumber) throws RemoteException {
        this.hostName=hostName;
        this.port=port;
        this.rmiPortNumber=rmiPortNumber;
        this.gameManagerController=new GameManagerController();
    }

    /** RMI connection */
    public void startServerRMI() {

        Registry registry;


        try {

            Scanner s = new Scanner(System.in);

            //bind the object
            registry = LocateRegistry.createRegistry(1099);
            registry.rebind("GameManager", gameManagerController);

            // In alternativa si può eseguire il registro dalla cartella target con il comando
            // "rmiregistry [PORT] &"
            // fg per riportare in foreground
            // jobs per vedere i processi in background
            // e usare la seguente istruzione:
            // Naming.rebind("rmi://localhost/ChatRMI", server);

            System.out.println("[System] Server Object is ready:");

            //keep waiting new mesages from shell
            while (true) {
                System.out.println("ok AVA \n");
                //read a message ( and wait)
                String msg = s.nextLine().trim();

                //if there is no server skip
                if (gameManagerController.getGameManager().getAllPlayers() != null) {
                    System.out.println("\nList of logged players: \n");

                    for (Player p : gameManagerController.getGameManager().getAllPlayers()) {
                        System.out.println(p + ", ");
                    }

                } else System.out.println("vuota \n");

                try {
                    System.out.println(gameManagerController.showGames());
                } catch (NoGamesException e) {
                    System.out.println("ancora nessun gioco");
                }


            }

        } catch (IOException e) {
            System.out.println("[System] Server failed: " + e);
        }
    }
    /** Socket connection */
        public void startServerSocket () {

            ServerSocket serverSocket;
            try {
                serverSocket = new ServerSocket(port);
                System.out.println("Server is ready!");
                while (true) {
                    try {
                        Socket connection = serverSocket.accept();
                        System.out.println("Client accepted");
                        if (gameManagerController.getGameManager().getAllPlayers() != null) {
                            System.out.println("\nList of logged players: \n");

                            for (Player p : gameManagerController.getGameManager().getAllPlayers()) {
                                System.out.println(p + ", ");
                            }

                        } else System.out.println("vuota \n");

                        try {
                            System.out.println(gameManagerController.showGames());
                        } catch (NoGamesException e) {
                            System.out.println("ancora nessun gioco");
                        }

                    } catch (IOException e) {
                        break;
                    }
                }
            } catch (IOException e) {

            }
        }
    }
    /*
    Andrà implementato da qualche altra parte
    public static boolean isNumeric(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
*/


  /*  public static void main(String[] args) {
        String hostName;
        int portNumber = 0;
        int rmiPortNumber = 0;
        String rmiHostName;
        try {
            if (args.length == 3) {
                hostName = args[0];
                if (isNumeric(args[1]) && isNumeric(args[2])) {
                    portNumber = Integer.parseInt(args[1]);
                    rmiPortNumber = Integer.parseInt(args[2]);
                } else
                    System.exit(-1);

            }
            else
                System.exit(-1);

            ServerMain serverMain = new ServerMain(hostName,portNumber,rmiPortNumber);
            serverMain.startServer();


        } catch (IOException e) {

        }


    }
/*
   public static void main (String[] argv) {
        try {

            Scanner s = new Scanner(System.in);

            //create the object to be exposed
            GameManagerControllerInterface server =  new GameManagerController();



            //bind the object
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("GameManager", server);

            // In alternativa si può eseguire il registro dalla cartella target con il comando
            // "rmiregistry [PORT] &"
            // fg per riportare in foreground
            // jobs per vedere i processi in background
            // e usare la seguente istruzione:
            // Naming.rebind("rmi://localhost/ChatRMI", server);

            System.out.println("[System] Server Object is ready:");

            //keep waiting new mesages from shell
            while(true){
                System.out.println("ok AVA \n");
                //read a message ( and wait)
                String msg=s.nextLine().trim();

                //if there is no server skip
                if (server.getGameManager().getAllPlayers()!=null){
                    System.out.println("\nList of logged players: \n" );

                    for(Player p : server.getGameManager().getAllPlayers()){
                        System.out.println(p+ ", ");
                    }

                } else System.out.println("vuota \n");

                try{System.out.println(server.showGames());}
                catch (NoGamesException e){
                    System.out.println("ancora nessun gioco");
                }

            }

        }catch (Exception e) {
            System.out.println("[System] Server failed: " + e);
        }
    }

}

*/
