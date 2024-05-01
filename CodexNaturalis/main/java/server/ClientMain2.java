package main.java.server;

import main.java.Exceptions.AlreadyJoinedException;
import main.java.Exceptions.GameIsFullException;
import main.java.Exceptions.NicknameAlreadyTakenException;
import main.java.Exceptions.NoGamesException;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class ClientMain2 {
    private int id ;
    private String nickname = null;

    public static void main (String[] argv) {
        try {
            String nickname = null;

            //set up
            Scanner s=new Scanner(System.in);

            //get the server remote object
            Registry registry = LocateRegistry.getRegistry();
            GameManagerControllerInterface server = (GameManagerControllerInterface) registry.lookup("GameManager");



            // In alternativa il lookup si può fare direttamente tramite l'URL!
            // ChatInterface server = (ChatInterface) Naming.lookup("rmi://localhost/ABC");

            while(true){
                try {

                    System.out.println("Enter Your name and press Enter:");
                    nickname =s.nextLine().trim();



                    server.setNickname(nickname);


                    break;
                }
              catch(NicknameAlreadyTakenException e){
                  System.out.println(e.getMessage());
              }
            }

            String msg= nickname + " got connected";
            server.send(msg);

            label:
            while (true){
            System.out.println("join game (join) or create game (create):");
                String input = s.nextLine().trim();
                switch (input){
                    case "join":
                        try {
                            System.out.println(server.showGames());
                            System.out.println("insert a game id:");
                            int id = Integer.parseInt(s.nextLine().trim());
                            server.joinGame(id, nickname);
                            break label;

                        }catch (NoGamesException e){
                            System.out.println(e.getMessage());
                        }
                        catch (AlreadyJoinedException e){
                            System.out.println(e.getMessage());
                        }
                        catch (GameIsFullException e){
                            System.out.println(e.getMessage());
                        }
                        break;

                    case "create":
                        server.createGame(nickname);
                        break label;



                    default:
                        System.out.println("invalid command");
                        break;
                }

                }



            //set up the server remote object with the te remote object of the client
           // server.setClient(client);

            //keep sending msgs
            System.out.println("fine demo");

        }catch (Exception e) {
            System.out.println("[System] Server failed: " + e);
            e.printStackTrace();
        }
    }
}
