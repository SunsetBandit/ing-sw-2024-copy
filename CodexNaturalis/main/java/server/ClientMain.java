package main.java.server;

import main.java.Exceptions.NicknameAlreadyTakenException;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class ClientMain {
    private int id ;
    private String nickname = null;

    public static void main (String[] argv) {
        try {
            int id ;
            String nickname = null;


            //set up
            Scanner s=new Scanner(System.in);


            //create the instance of the client


            //get the server remote object
            Registry registry = LocateRegistry.getRegistry();
            GameManagerControllerInterface server = (GameManagerControllerInterface) registry.lookup("GameManager");

            // In alternativa il lookup si può fare direttamente tramite l'URL!
            // ChatInterface server = (ChatInterface) Naming.lookup("rmi://localhost/ABC");

            while(true){
                try {
                    System.out.println("Enter Your name and press Enter:");
                    String name=s.nextLine().trim();
                    id=server.setNickname(name);
                    nickname= name;
                    break;
                }
              catch(NicknameAlreadyTakenException e){
                  System.out.println(e.getMessage());
              }
            }

            //send a msg to the server that is conneted
            String msg="["+server.getGameManager().getAllPlayers()+"] got connected";
            //server.send(msg);

            System.out.println("[System] Chat Remote Object is ready:");

            //set up the server remote object with the te remote object of the client
           // server.setClient(client);

            //keep sending msgs
            while(true){
                msg=s.nextLine().trim();

            }

        }catch (Exception e) {
            System.out.println("[System] Server failed: " + e);
        }
    }
}
