package main.java.server;

import main.java.server.controller.GameManagerController;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class ServerMain {

   public static void main (String[] argv) {
        try {

            Scanner s = new Scanner(System.in);

            //create the object to be exposed
            GameManagerControllerInterface server = new GameManagerController();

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
                //read a message ( and wait)
                String msg=s.nextLine().trim();

                //if there is no server skip
                if (server.getGameManager().getAllPlayers()!=null){
                    System.out.println("\nList of logged players: \n" );

                    for(Player p : server.getGameManager().getAllPlayers()){
                        System.out.println(p+ ", ");
                    }

                }
            }

        }catch (Exception e) {
            System.out.println("[System] Server failed: " + e);
        }
    }

}


