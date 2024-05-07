package main.java.client;

import main.java.Exceptions.*;
import main.java.server.controller.GameController;
import main.java.server.model.game.Game;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;
import main.java.view.CommandLineInterface;

import java.io.File;
import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.InputMismatchException;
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


            /** Choosing a nickname: */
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

            /** Lobby loop: */
            label:
            while (true) {
                cli.clear();
                client.drawLobby(server.getGameManager(), 2);
                System.out.println("!join, !create or !start a game:");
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
                            System.out.println("Pick a valid number.");
                            TimeUnit.SECONDS.sleep(3);
                        }
                        break;

                    case "!create":
                        id = server.createGame(nickname);
                        cli.clear();
                        client.drawLobby(server.getGameManager(), 2);
                        System.out.println("You crated a new game. Your game id is:" + id);
                        selectColor(cli, client, nickname, id, s, server);

                        break;

                    case "!start":
                        /** start game */
                            try {
                                server.startGame(nickname);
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
            gameController = server.getGameManager().findGameControllerByGameId(id);
            //GameControllerInterface gameController = server.getGameManager().findGameControllerByGame(server.getGameManager().findGameById(id));

            /** First turn: */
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
                            System.out.println("Invalid command.");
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
                    System.out.println("Choose a side to place your starter card : !front or !back");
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
                            System.out.println("Invalid command.");
                            break;


                    }
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                    e.printStackTrace();
                }
            }

            /** Main game loop:*/
            while (true) {
                try {
                    System.out.println("insert a command");
                    String action = s.nextLine().trim();

                    switch (action) {
                        case "!commonarea":
                            client.drawCommonArea(server.getGameManager().findGameById(id), server.getGameManager().findPlayerByNickname(nickname));
                            break;
                        case "!playingarea": //showcommonarea
                            client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                            break;
                        case "!chat": //showcommonarea
                            try{
                                File chat = new File("main/resources/chat");
                                client.drawChat(chat);
                            }catch(IOException e){
                                throw new IOException("Cannot open chat file.");
                            }
                            break;

                        case "!placecard":
                            client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                            if(!client.isTurnFlag())System.out.println("It is not your turn.");
                            else if (!client.isPlaceFlag())System.out.println("You already placed a card this turn.");
                            else {
                                int index;
                                boolean side;
                                int X;
                                int Y;
                                placecard:
                                while (true) {
                                    cardpicking:
                                    while (true) {
                                        System.out.println("Pick a card from your hand: 1, 2, 3");
                                        String card = s.nextLine().trim();
                                        switch (card) {
                                            case "1":
                                                index = 0;
                                                break cardpicking;
                                            case "2":
                                                index = 1;
                                                break cardpicking;
                                            case "3":
                                                index = 2;
                                                break cardpicking;
                                            default:
                                                client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                                                System.out.println("Index not valid.");
                                                break;
                                        }
                                    }

                                    side:
                                    while (true) {
                                        System.out.println("Place !front or !back side?:");
                                        String choice = s.nextLine().trim();
                                        switch (choice) {
                                            case "!front":
                                                side = false;
                                                break side;
                                            case "!back":
                                                side = true;
                                                break side;
                                            default:
                                                client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                                                System.out.println("Invalid command");
                                                break;
                                        }
                                    }
                                    placing:
                                    while (true) {
                                        coords:
                                        while (true) {
                                            try {
                                                client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                                                System.out.print("Insert X coordinate: ");
                                                X = s.nextInt();
                                                System.out.print("Insert Y coordinate: ");
                                                Y = s.nextInt();
                                                break coords;
                                            } catch (InputMismatchException e) {
                                                System.out.println(e.getMessage());
                                            }
                                        }

                                        try {
                                            gameController.placeCard(index, nickname, side, X, Y);
                                            break placecard;
                                        } catch (RuntimeException | NotPlaceableException e) {
                                            System.out.println(e.getMessage());
                                        } catch (GoldCostException e) {
                                            System.out.println(e.getMessage());
                                            break placing;
                                        }
                                    }
                                }
                            }
                            break;

                        case "!draw":
                            client.drawCommonArea(server.getGameManager().findGameById(id), server.getGameManager().findPlayerByNickname(nickname));
                            if(!client.isTurnFlag())System.out.println("It is not your turn.");
                            else if (!client.isDrawFlag())System.out.println("Place a card before drawing");
                            else{
                                draw:
                                while(true) {
                                    System.out.println("Draw from !commoncards or from !decks?");
                                    String choice = s.nextLine().trim();
                                    switch (choice) {
                                        case "!commoncards":
                                            commoncards:
                                            while(true){
                                                System.out.println("Pick a card: 0, 1, 2, 3");
                                                try {
                                                    int input = Integer.parseInt(s.nextLine().trim());
                                                    if (input == 0 || input == 1) {
                                                        gameController.drawCommonCard("Resource", input, nickname);
                                                        break draw;
                                                    }
                                                    else if (input == 2 || input == 3) {
                                                        gameController.drawCommonCard("Gold", input - 2, nickname);
                                                        break draw;
                                                    }
                                                    else System.out.println("invalid number");

                                                }catch (NumberFormatException e) {
                                                    System.out.println("Pick a valid number");
                                                }
                                            }
                                           // break;

                                        case "!decks":
                                            decks:
                                            while (true){
                                                System.out.println("Pick a deck: Resource or Gold?");
                                                String input = s.nextLine().trim();
                                                switch (input.toLowerCase()){
                                                    case "resource":
                                                        gameController.drawDeckCard("resource", nickname);
                                                        break draw;
                                                    case "gold":
                                                        gameController.drawDeckCard("gold",nickname);
                                                        break draw;
                                                    default:
                                                        System.out.println("Invalid choice");
                                                        break;
                                                }
                                            }
                                           // break;

                                        default:
                                            System.out.println("Invalid command.");
                                            break;
                                    }



                                }

                            }
                            break;
                        default: //todo: write in the chat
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


