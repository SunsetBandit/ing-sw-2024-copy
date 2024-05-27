package main.java.server;

import main.java.server.controller.RMI.GameManagerController;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class DemoRMIServerMain {

    public static void main (String[] argv) {
        String workingDirectory = System.getProperty("user.dir");
        String hostName = "localhost";
        System.setProperty("java.security.policy","file:///tmp/test.policy");
        System.setProperty("java.rmi.server.hostname",hostName);


        System.out.println("Working Directory: " + workingDirectory);
        try {
            int port = 1099;
            Scanner s = new Scanner(System.in);

            //create the object to be exposed
            GameManagerControllerInterface server =  new GameManagerController();



            //bind the object
            Registry registry = LocateRegistry.createRegistry(port);
            registry.rebind("GameManager", server);

            // In alternativa si può eseguire il registro dalla cartella target con il comando
            // "rmiregistry [PORT] &"
            // fg per riportare in foreground
            // jobs per vedere i processi in background
            // e usare la seguente istruzione:
            Naming.rebind("GameManager", server);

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

                try{
                    System.out.println(server.showGames());
                }catch (Exception e){
                    e.printStackTrace();
                }
            }

        }catch (Exception e) {
            System.out.println("[System] Server failed: " + e);
        }
    }

}
