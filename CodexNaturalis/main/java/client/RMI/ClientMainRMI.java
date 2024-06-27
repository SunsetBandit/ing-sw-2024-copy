package main.java.client.RMI;

import main.java.Exceptions.*;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;
import main.java.view.CommandLineInterface;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

/**
 * Main client class for the RMI-based game application.
 * This class handles the client-side interactions, including connecting to the server,
 * managing game states, and processing user inputs.
 */
public class ClientMainRMI {

    private static CommandLineInterface cli = new CommandLineInterface();
    private static String nickname;  // identificatore univoco del giocatore
    private static int id = 0;// identificatore univoco della partita
    private static GameControllerInterface gameController;
    private static Scanner s ;
    private static SkeletonInterface client ;
    private static GameManagerControllerInterface server;



    /**
     * Default constructor for the ClientMainRMI class.
     *
     * @throws RemoteException if an RMI error occurs
     */
    public ClientMainRMI() throws RemoteException {
    }

    /**
     * Main method that starts the client application.
     * Initializes the scanner, connects to the server, and manages the main game flow.
     *
     * @param argv command line arguments
     */
    public static void main(String[] argv) {

        try {
            s = new Scanner(System.in);


            cli.drawStartScreen(0);


            //gets the server remote object
            Registry registry = LocateRegistry.getRegistry();
            server = (GameManagerControllerInterface) registry.lookup("GameManager");
            client = new Skeleton(server);

            TimeUnit.SECONDS.sleep(1);
            cli.clear();
            cli.drawStartScreen(1);

            chooseNickname();
            lobby();
            objective();
            startercard();
            mainGame();

        } catch(Exception e){
            System.out.println("[System] Server failed: " + e);
            e.printStackTrace();
        }
        //keep sending msgs
        System.out.println("End of the game");
    }



    /**
     * Prompts the user to choose a nickname and handles potential exceptions.
     *
     * @throws RemoteException if an RMI error occurs
     * @throws InterruptedException if the thread is interrupted
     */
            private static void chooseNickname() throws RemoteException, InterruptedException {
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
                    } catch (CrashedPlayerReturnException e) {
                        System.out.println("Bentornato");
                        switch (server.getGameManager().findPlayerByNickname(nickname).getGameState()){
                            case Player.GameState.LOBBY:
                                lobby();
                                return;

                            case Player.GameState.STARTERCARD:
                                id = server.getGameIdFromNickname(nickname);
                                gameController= server.getGameManager().findGameControllerByGameId(id);
                                startercard();
                                return;
                            case Player.GameState.OBJECTIVE:
                                id = server.getGameIdFromNickname(nickname);
                                gameController= server.getGameManager().findGameControllerByGameId(id);
                                objective();
                                return;
                            case Player.GameState.MAINGAME:
                                id = server.getGameIdFromNickname(nickname);
                                gameController= server.getGameManager().findGameControllerByGameId(id);
                                try {
                                    cli.clear();
                                    client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                                } catch (RemoteException a) {
                                    throw new RuntimeException(a);
                                }
                                mainGame();
                                return;
                            case Player.GameState.MIDTURN:
                                id = server.getGameIdFromNickname(nickname);
                                gameController= server.getGameManager().findGameControllerByGameId(id);
                                mainGame();
                                return;
                            case Player.GameState.ENDED:
                                lobby();
                                return;

                        }
                        break;
                    }

                }

                //messaggio stampato sul server
                String msg = nickname + " got connected";
                server.send(msg);
                lobby();

            }

    /**
     * Handles the lobby where the player can join or create a game.
     *
     * @throws RemoteException if an RMI error occurs
     * @throws InterruptedException if the thread is interrupted
     */
            private static void lobby() throws RemoteException, InterruptedException {
                label:
                while (true) {
                    cli.clear();
                    client.drawLobby(server.getGameManager(), 2);
                    System.out.println("!join or !create:");
                    String input = s.nextLine().trim();

                    switch (input) {
                        case "!join":
                            try {
                                //System.out.println(server.showGames());
                                cli.clear();
                                client.drawLobby(server.getGameManager(), 2);
                                server.showGames(); // here only to throw NoGamesExeption
                                System.out.println("Insert a game id:");
                                id = Integer.parseInt(s.nextLine().trim()); //numberformatexception
                                server.joinGame(id, nickname); //nogames, alreadyjoined, gameisfull
                                System.out.println("You joined the game with id: " + id);
                                selectColor(cli, client, nickname, id, s, server);
                                break label;

                            } catch (NumberFormatException e) {
                                System.out.println("Pick a valid number.");
                                TimeUnit.SECONDS.sleep(3);
                            } catch (GameIsFullException | NoGamesException | AlreadyJoinedException |
                                     GameAlreadyStartedException e) {
                                System.out.println(e.getMessage());
                                TimeUnit.SECONDS.sleep(3);
                            }
                            break;

                        case "!create":
                            try {
                                id = server.createGame(nickname);
                                cli.clear();
                                client.drawLobby(server.getGameManager(), 2);
                                System.out.println("You created a new game. Your game id is: " + id);
                                selectColor(cli, client, nickname, id, s, server);
                            }catch (RemoteException e){

                            }

                            break label;

                        default:
                            System.out.println("Invalid command.");
                    }

                }
                gameController = server.getGameManager().findGameControllerByGameId(id);
                preGame();
            }

    /**
     * Manages the pre-game state where the host can start the game, or exit the current game he is logged in.
     *
     * @throws RemoteException if an RMI error occurs
     * @throws InterruptedException if the thread is interrupted
     */

            private static void preGame() throws RemoteException, InterruptedException {

                cicle:
                while(!server.getGameManager().findGameById(id).isStarted()){//todo once it bugged, understand why
                    cli.clear();
                    client.drawLobby(server.getGameManager(), 2);

                    if(server.isHost(id, nickname)){
                        System.out.println("!start the game when you are ready");
                    } else{
                        System.out.println("Waiting for the host to start the game");
                    }
                    System.out.println("!exit to leave the current game");

                    String action = s.nextLine().trim();

                    switch (action) {
                        case "!start":
                            /** start game */
                            try {
                                server.startGame(nickname);
                                break cicle ;
                            } catch (RemoteException | NotTheHostException |NotEnoughPlayersException | NoPlayersInitializedException e) {
                                System.out.println(e.getMessage());
                                TimeUnit.SECONDS.sleep(3);
                            }
                            break;

                        case "!exit":
                            try{
                                server.exitGame(id, nickname);
                                lobby();
                                return;
                            } catch (GameAlreadyStartedException e) {
                                System.out.println(e.getMessage());
                            }
                            break;

                        default:
                            System.out.println("Invalid command.");
                    }
                }
                objective();
            }


    /**
     * Manages the objective selection phase.
     *
     * @throws RemoteException if an RMI error occurs
     */
            private static void objective() throws RemoteException {
                label:
                while (true) {
                    try {
                        cli.clear();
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
                startercard();
            }

    /**
     * Manages the placement of the starter card.
     *
     * @throws RemoteException if an RMI error occurs
     */
            private static void startercard() throws RemoteException {
                try {
                    cli.clear();
                    client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }

                label:
                while (true) {
                    try {
                        System.out.println("Choose a side to place your starter card : !front or !back");
                        String action = s.nextLine().trim();

                        switch (action) {
                            case "!front":
                                gameController.placeStarterCard(0, nickname, false);
                                gameController.drawStartingHand(nickname);
                                break label;
                            case "!back":
                                gameController.placeStarterCard(0, nickname, true);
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
                mainGame();

            }

    /**
     * Starts a file watcher to monitor changes in the chat file and refresh the chat screen.
     *
     * @param filePath the path to the chat file
     * @return the thread running the file watcher
     */
    private static Thread startFileWatcher(String filePath) {
        Path path = Paths.get(filePath);
        try {
            WatchService watchService = FileSystems.getDefault().newWatchService();
            path.getParent().register(watchService, StandardWatchEventKinds.ENTRY_MODIFY);

            Thread fileWatcherThread = new Thread(() -> {
                try {
                    WatchKey key;
                    while ((key = watchService.take()) != null) {
                        for (WatchEvent<?> event : key.pollEvents()) {
                            if (event.kind() == StandardWatchEventKinds.ENTRY_MODIFY) {
                                File chat = new File("main/resources/chat");
                                client.drawChat(chat);
                            }
                        }
                        key.reset();
                    }
                } catch (InterruptedException e) {

                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            fileWatcherThread.setDaemon(true);
            fileWatcherThread.start();
            return fileWatcherThread;
        } catch (IOException e) {
            e.printStackTrace();
            return null; //bo cambiare
        }

    }

    /**
     * Main game loop that processes user commands and interacts with the game controller.
     *
     * @throws RemoteException if an RMI error occurs
     */
        private static void mainGame() throws RemoteException {


            while (server.getGameManager().findPlayerByNickname(nickname).getGameState()!= Player.GameState.ENDED) {
                try {
                    System.out.println("insert a command (!help to see commands)");
                    String action = s.nextLine().trim();

                    switch (action) {
                        case "!commonarea":
                            client.drawCommonArea(server.getGameManager().findGameById(id), server.getGameManager().findPlayerByNickname(nickname));
                            break;
                        case "!playingarea":
                            client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                            break;


                        case "!placecard":
                            client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                            if (!client.isTurnFlag()) System.out.println("It is not your turn.");
                            else if (!client.isPlaceFlag())
                                System.out.println("You already placed a card this turn.");
                            else if (client.isDrawFlag())
                                System.out.println("You are a card short, draw one");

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
                                               // client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                                                System.out.print("Insert X coordinate: ");
                                                X = Integer.parseInt(s.nextLine().trim()); //numberformatexception
                                                System.out.print("Insert Y coordinate: ");
                                                Y = Integer.parseInt(s.nextLine().trim()); //numberformatexception
                                                break coords;
                                            } catch (InputMismatchException e) {
                                                System.out.println(e.getMessage());
                                            }catch (NumberFormatException e){
                                                System.out.println("input not valid");
                                            }
                                        }

                                        try {
                                            gameController.placeCard(index, nickname, side, X, Y); //questo stampa
                                            break placecard;
                                        } catch (RuntimeException | NotPlaceableException e) {
                                            System.out.println(e.getMessage());
                                        } catch (GoldCostException e) {
                                            System.out.println(e.getMessage());
                                            break placing;
                                        }
                                    }
                                    client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));

                                }
                            }
                            break;

                        case "!draw":
                            client.drawCommonArea(server.getGameManager().findGameById(id), server.getGameManager().findPlayerByNickname(nickname));
                            if (!client.isTurnFlag()) System.out.println("It is not your turn.");
                            else if (!client.isDrawFlag()) System.out.println("Place a card before drawing");
                            else {
                                draw:
                                while (true) {
                                    System.out.println("Draw from !commoncards or from !decks?");
                                    String choice = s.nextLine().trim();
                                    switch (choice) {
                                        case "!commoncards":
                                            commoncards:
                                            try {
                                                while (true) {
                                                    System.out.println("Pick a card: 0, 1, 2, 3");
                                                    try {
                                                        int input = Integer.parseInt(s.nextLine().trim());
                                                        if (input == 0 || input == 1) {
                                                            gameController.drawCommonCard("Resource", input, nickname);
                                                            break draw;
                                                        } else if (input == 2 || input == 3) {
                                                            gameController.drawCommonCard("Gold", input - 2, nickname);
                                                            break draw;
                                                        } else System.out.println("invalid number");

                                                    } catch (NumberFormatException e) {
                                                        System.out.println("Pick a valid number");
                                                    }
                                                }

                                            }catch(IndexOutOfBoundsException e){
                                                System.out.println("There is no card to draw in that position");

                                            }
                                             break;

                                        case "!decks":
                                            decks:
                                            try {
                                                while (true) {
                                                    System.out.println("Pick a deck: Resource or Gold?");
                                                    String input = s.nextLine().trim();
                                                    switch (input.toLowerCase()) {
                                                        case "resource":
                                                            gameController.drawDeckCard("resource", nickname);
                                                            break draw;
                                                        case "gold":
                                                            gameController.drawDeckCard("gold", nickname);
                                                            break draw;
                                                        default:
                                                            System.out.println("Invalid choice");
                                                            break;
                                                    }
                                                }
                                            }catch(DeckIsFinishedException e){
                                                System.out.println(e.getMessage());
                                            }
                                            break;

                                        default:
                                            System.out.println("Invalid command.");
                                            break;
                                    }


                                }

                            }
                            break;
                        case "!help":
                            cli.clear();
                            cli.drawCommands(6);
                            help:
                            while (true){
                                String input = s.nextLine().trim();
                                switch (input){
                                    case "!back":
                                        client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                                        break help;
                                    default: System.out.println("Invalid command.");
                                }
                            }
                            break;
                        case "!rules":

                            cli.clear();
                            cli.drawCommands(7);
                            rules:
                            while (true){
                                System.out.println("!back to return to the game");

                                String input = s.nextLine().trim();
                                switch (input){
                                    case "!back":
                                        client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                                        break rules;
                                    default: System.out.println("Invalid command.");
                                }
                            }
                            break;
                        case "!chat":
                            try {

                                Thread filewatcher = startFileWatcher("main/resources/chat");
                                chat:
                                while (true){
                                    client.refreshChat();
                                    File chat = new File("main/resources/chat");
                                    //client.drawChat(chat);
                                    String input = s.nextLine().trim();



                                    switch (input){
                                        case "!back":
                                            filewatcher.interrupt();
                                            client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                                            break chat;

                                        default:
                                            gameController.messageToChat(input, nickname);
                                    }
                                }


                            } catch (Exception e) {
                                e.printStackTrace();
                            }

//
                            break;
                        default: //todo: write in the chat
                            break;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            try {
                System.out.println("gioco finito");
                String color = s.nextLine().trim();
                server.exitGame(id, nickname);  //todo questo esplode, risolvere
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }


        } //fine main game loop


    /**
     * Prompts the user to select a color for their player in the lobby.
     *
     * @param cli the command line interface
     * @param client the client interface
     * @param nickname the player's nickname
     * @param id the game ID
     * @param s the scanner for user input
     * @param server the game manager controller interface
     * @throws RemoteException if an RMI error occurs
     */

    private static void selectColor(CommandLineInterface cli, SkeletonInterface client, String nickname, int id, Scanner s, GameManagerControllerInterface server) throws RemoteException {
        while (true) {
            try {
                System.out.println("Pick a color:");
                System.out.println(server.showColors(id));
                String color = s.nextLine().trim();
                if (server.getGameManager().findPlayerByNickname(nickname).getGameState().equals(Player.GameState.OBJECTIVE))return;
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


