package main.java.server;

import main.java.Exceptions.*;
import main.java.server.model.game.GameManager;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.view.CommandLineInterface;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class ClientMain {
    public static void main (String[] argv) {
        CommandLineInterface cli = new CommandLineInterface();
        try {
            cli.drawStartScreen(3);
            TimeUnit.SECONDS.sleep(1);
            cli.clear();
            cli.drawStartScreen(0);
            String nickname;
            int id = 0;

            //set up
            Scanner s=new Scanner(System.in);

            //get the server remote object
            Registry registry = LocateRegistry.getRegistry();
            GameManagerControllerInterface server = (GameManagerControllerInterface) registry.lookup("GameManager");
            TimeUnit.SECONDS.sleep(1);
            cli.clear();
            cli.drawStartScreen(1);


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
                cli.clear();
                cli.drawLobby(server.getGameManager(),2);
                System.out.println("Join, create or start a game:");
                String input = s.nextLine().trim();
                switch (input){
                    case "!join":
                        try {
                            System.out.println(server.showGames()); //nogamesexception
                            System.out.println("Insert a game id:");
                            id = Integer.parseInt(s.nextLine().trim()); //numberformatexception
                            server.joinGame(id, nickname); //nogames, alreadyjoined, gameisfull
                            System.out.println("You joined the game wirh id"+ id);
                            while(true){
                                try{
                                    System.out.println(server.showColors(id));
                                    System.out.println("Pick a color:") ;
                                    String color =s.nextLine().trim();


                                    server.setColor(id , nickname, color);

                                    break;

                                }catch(Exception e){

                                }

                            }
                            break;

                        }catch (GameIsFullException e){
                            System.out.println(e.getMessage());
                            TimeUnit.SECONDS.sleep(2);
                        }
                        catch (NoGamesException e){
                            System.out.println(e.getMessage());
                            TimeUnit.SECONDS.sleep(2);
                        }
                        catch (AlreadyJoinedException e){
                            System.out.println(e.getMessage());
                            TimeUnit.SECONDS.sleep(2);
                        }

                        catch (NumberFormatException e){
                            System.out.println("pick a valid number");

                        }

                        break;

                    case "!create":
                        id = server.createGame(nickname);
                        System.out.println("You crated a new game. Your game id is:"+ id);
                        while(true){
                            try{
                                System.out.println(server.showColors(id));
                                System.out.println("pick a color:") ;
                                String color =s.nextLine().trim();


                                server.setColor(id , nickname, color);

                                break;

                            }catch(Exception e){
                                System.out.println(e.getMessage());
                            }

                        }
                        break;
                    case "!start":
                        try {
                            server.startGame(nickname);
                        }catch (Exception e){
                            System.out.println(e.getMessage());
                        }
                        break;

                    default:
                        System.out.println("Invalid command.");
                }
                /** scegliere un colore*/

            }







        }catch (Exception e) {
            System.out.println("[System] Server failed: " + e);
            e.printStackTrace();
        }
        //keep sending msgs
        System.out.println("fine demo");
    }
}
