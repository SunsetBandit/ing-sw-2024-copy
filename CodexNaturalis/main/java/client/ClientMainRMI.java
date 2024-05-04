package main.java.client;

import main.java.Exceptions.*;
import main.java.server.controller.GameController;
import main.java.server.model.game.Game;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;
import main.java.view.CommandLineInterface;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class ClientMainRMI {
    public static void main (String[] argv) {
        CommandLineInterface cli = new CommandLineInterface();
        try {


                    cli.drawStartScreen(0);


            String nickname;  // identificatore univoco del giocatore
            int id = 0;// identificatore univoco della partita

            //set up
            Scanner s=new Scanner(System.in);

            //get the server remote object
            Registry registry = LocateRegistry.getRegistry();
            GameManagerControllerInterface server = (GameManagerControllerInterface) registry.lookup("GameManager");

                    TimeUnit.SECONDS.sleep(1);
                    cli.clear();
                    cli.drawStartScreen(1);

            SkeletonInterface client = new Skeleton();


            /** scegliere un nickname che sarà poi l'unico identificatore univoco del player, viene salvato anche il riferimetno al client*/
            while(true){
                try {
                    System.out.println("Enter Your name and press Enter:");
                    nickname =s.nextLine().trim();
                    server.setNickname(nickname , client);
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
            while (true) {
               // cli.clear();
               // cli.drawLobby(server.getGameManager(), 2);
                System.out.println("!join or !create a game:");
                String input = s.nextLine().trim();
                switch (input) {
                    case "!join":
                        try {
                            System.out.println(server.showGames()); //nogamesexception
                            System.out.println("Insert a game id:");
                            id = Integer.parseInt(s.nextLine().trim()); //numberformatexception
                            server.joinGame(id, nickname); //nogames, alreadyjoined, gameisfull
                            System.out.println("You joined the game wirh id" + id);

                        } catch (GameIsFullException | NoGamesException | AlreadyJoinedException e) {
                            System.out.println(e.getMessage());
                            TimeUnit.SECONDS.sleep(2);
                        } catch (NumberFormatException e) {
                            System.out.println("pick a valid number");

                        }
                        break label;

                    case "!create":
                        id = server.createGame(nickname);
                        System.out.println("You crated a new game. Your game id is:" + id);

                        break label;

                    default:
                        System.out.println("Invalid command.");
                }

            }

            GameControllerInterface gameController =server.getGameManager().findGameControllerByGame(server.getGameManager().findGameById(id));

                /** scegliere un colore*/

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


            //System.out.println(server.getGameManager().findGameById(id));


            /** start game */
            while(true){
                try {String color =s.nextLine().trim();
                    server.startGame(nickname);
                    break;
                }catch (Exception e){
                    System.out.println(e.getMessage());
                    e.printStackTrace();
                }

            }



            /** azioni disponibili durante la partita*/
           //todo sviluppare questo while in armonia con gamecontroller e gamenotifier per completare demo di gioco

            while(true) {
                try {
                    String action = s.nextLine().trim();

                    switch (action) {
                        case "!commonarea": //showcommonarea
                            break;
                        case "!objectives": //showcommonarea
                            break;
                        case "!playingscreen": //showcommonarea
                            break;
                        case "!chat": //showcommonarea
                            break;
                        case "!placecard":


                            break;
                        case "!draw":
                            break;
                        default: //write in the chat
                            break;





                    }
                }catch(Exception e){

                }
            }



        }catch (Exception e) {
            System.out.println("[System] Server failed: " + e);
            e.printStackTrace();
        }
        //keep sending msgs
        System.out.println("fine demo");
    }


}


