package main.java.server;

import main.java.Exceptions.AlreadyJoinedException;
import main.java.Exceptions.GameIsFullException;
import main.java.Exceptions.NicknameAlreadyTakenException;
import main.java.Exceptions.NoGamesException;
import main.java.server.model.game.GameManager;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class ClientMain {
    public static void main (String[] argv) {
        try {
            String nickname;
            int id = 0;

            //set up
            Scanner s=new Scanner(System.in);

            //get the server remote object
            Registry registry = LocateRegistry.getRegistry();
            GameManagerControllerInterface server = (GameManagerControllerInterface) registry.lookup("GameManager");



            // In alternativa il lookup si può fare direttamente tramite l'URL!
            // ChatInterface server = (ChatInterface) Naming.lookup("rmi://localhost/ABC");

            /** scegliere un nickname che sarà poi l'unico identificatore univoco del player*/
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

            //messaggio stampato sul server
            String msg= nickname + " got connected";
            server.send(msg);

            /** sequenza per creare un gioco o unirsi a una partita esistente*/
            label:
            while (true){
            System.out.println("join game (join) or create game (create):");
                String input = s.nextLine().trim();
                switch (input){
                    case "join":
                        try {
                            System.out.println(server.showGames()); //nogamesexception
                            System.out.println("insert a game id:");
                            id = Integer.parseInt(s.nextLine().trim()); //numberformatexception
                            server.joinGame(id, nickname); //nogames, alreadyjoined, gameisfull
                            System.out.println("You joined the game wirh id"+ id);
                            break label;

                        }catch (GameIsFullException e){
                            System.out.println(e.getMessage());
                        }
                        catch (NoGamesException e){
                            System.out.println(e.getMessage());
                        }
                        catch (AlreadyJoinedException e){
                            System.out.println(e.getMessage());
                        }

                        catch (NumberFormatException e){
                            System.out.println("pick a valid number");
                        }

                        break;

                    case "create":
                        id = server.createGame(nickname);
                        System.out.println("You crated a new game. Your game id is:"+ id);

                        break label;

                    default:
                        System.out.println("invalid command");
                        break;
                }

            }



            /** scegliere un colore*/
            while(true){
                try{
                    System.out.println(server.showColors(id)) ;
                    System.out.println("pick a color:") ;
                    String color =s.nextLine().trim();


                   server.setColor(id , nickname, color);

                    break;

                }catch(Exception e){

                }

            }

            //keep sending msgs
            System.out.println("fine demo");

        }catch (Exception e) {
            System.out.println("[System] Server failed: " + e);
            e.printStackTrace();
        }
    }
}
