package main.java.client;

import main.java.Exceptions.*;
import main.java.server.controller.GameController;
import main.java.server.model.game.Game;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;
import main.java.view.CommandLineInterface;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class ClientMainRMI {
    public static void main(String[] argv) {
        CommandLineInterface cli = new CommandLineInterface();
        try {


            cli.drawStartScreen(0);


            String nickname;  // identificatore univoco del giocatore
            int id = 0;// identificatore univoco della partita
            GameControllerInterface gameController;

            //set up
            Scanner s = new Scanner(System.in);

            //get the server remote object
            Registry registry = LocateRegistry.getRegistry();
            GameManagerControllerInterface server = (GameManagerControllerInterface) registry.lookup("GameManager");

            TimeUnit.SECONDS.sleep(1);
            cli.clear();
            cli.drawStartScreen(1);

            SkeletonInterface client = new Skeleton();


            /** scegliere un nickname che sarà poi l'unico identificatore univoco del player, viene salvato anche il riferimetno al client*/
            while (true) {
                try {
                    System.out.println("Enter Your name and press Enter:");
                    nickname = s.nextLine().trim();
                    server.setNickname(nickname, client);
                    break;
                } catch (NicknameAlreadyTakenException e) {
                    cli.clear();
                    cli.drawStartScreen(1);
                    System.out.println(e.getMessage());
                }
            }

            //messaggio stampato sul server
            String msg = nickname + " got connected";
            server.send(msg);

            /** sequenza per creare un gioco o unirsi a una partita esistente*/
            label:
            while (true) {
                cli.clear();
                client.drawLobby(server.getGameManager(), 2);
                System.out.println("!join or !create a game:");
                String input = s.nextLine().trim();
                switch (input) {
                    case "!join":
                        try {
                            //System.out.println(server.showGames());
                            cli.clear();
                            client.drawLobby(server.getGameManager(), 2);
                            server.showGames();
                            System.out.println("Insert a game id:");
                            id = Integer.parseInt(s.nextLine().trim()); //numberformatexception
                            server.joinGame(id, nickname); //nogames, alreadyjoined, gameisfull
                            System.out.println("You joined the game with id" + id);
                            selectColor(cli, client, nickname, id, s, server);
                        } catch (GameIsFullException | NoGamesException | AlreadyJoinedException e) {
                            System.out.println(e.getMessage());
                            TimeUnit.SECONDS.sleep(3);

                        } catch (NumberFormatException e) {
                            System.out.println("Pick a valid number");
                            TimeUnit.SECONDS.sleep(3);
                        }
                        break;

                    case "!create":
                        id = server.createGame(nickname);
                        cli.clear();
                        client.drawLobby(server.getGameManager(), 2);
                        System.out.println("You crated a new game. Your game id is:" + id);
                        selectColor(cli, client, nickname, id, s, server);
                        gameController = server.getGameManager().findGameControllerByGameId(id);
                        break;

                    case "!start":
                        /** start game */
                            try {
                                gameController = server.getGameManager().findGameControllerByGameId(id);                                server.startGame(nickname);
                                break label;
                            } catch (Exception e) {
                                System.out.println(e.getMessage());
                                TimeUnit.SECONDS.sleep(3);
                                break;
                            }



                    default:
                        System.out.println("Invalid command.");
                }

            }

            //GameControllerInterface gameController = server.getGameManager().findGameControllerByGame(server.getGameManager().findGameById(id));

            /** primo turno*/
            label:
            while (true) {
                try {
                    cli.drawObjectiveHand(server.getGameManager().findPlayerByNickname(nickname));
                    System.out.println("pick an objective card : !0 or !1");
                    String action = s.nextLine().trim();

                    switch (action) {
                        case "!0":
                            gameController.chooseObjective(0, nickname);
                            break label;
                        case "!1":
                            gameController.chooseObjective(1, nickname);
                            break label;

                        default:
                            System.out.println("invalid command" + id);
                            break;
                    }
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                    e.printStackTrace();
                }
            }


            label:
            while (true) {
                try {
                    System.out.println("choose a side to place your starter card : !front or !back" + id);
                    String action = s.nextLine().trim();

                    switch (action) {
                        case "!front":
                            gameController.placeStarterCard(0,nickname,false);
                            gameController.drawStartingHand(nickname);
                            break label;
                        case "!back":
                            gameController.placeStarterCard(0,nickname,true);
                            gameController.drawStartingHand(nickname);
                            break label;

                        default:
                            System.out.println("invalid command" + id);
                            break;


                    }
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                    e.printStackTrace();
                }
            }







            /** azioni disponibili durante la partita*/
            //todo sviluppare questo while in armonia con gamecontroller e gamenotifier per completare demo di gioco

            while (true) {
                try {
                    String action = s.nextLine().trim();

                    switch (action) {
                        case "!commonarea":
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
                } catch (Exception e) {

                }
            }


        } catch (Exception e) {
            System.out.println("[System] Server failed: " + e);
            e.printStackTrace();
        }
        //keep sending msgs
        System.out.println("fine demo");
    }

    private static void selectColor(CommandLineInterface cli, SkeletonInterface client, String nickname, int id, Scanner s, GameManagerControllerInterface server) throws RemoteException {
        while (true) {
            try {
                System.out.println("Pick a color:");
                System.out.println(server.showColors(id));
                String color = s.nextLine().trim();
                if (color.equalsIgnoreCase("blue") || color.equalsIgnoreCase("red") || color.equalsIgnoreCase("yellow") || color.equalsIgnoreCase("green") || color.equalsIgnoreCase("black")) {
                    server.setColor(id, nickname, color);
                } else {
                    throw new InvalidColorException("Invalid color.");
                }
                break;

            } catch (Exception e) {
                cli.clear();
                client.drawLobby(server.getGameManager(), 2);
                System.out.println(e.getMessage());
            }

        }


    }




}


