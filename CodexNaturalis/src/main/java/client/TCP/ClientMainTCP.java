package main.java.client.TCP;

import main.java.Exceptions.*;
import main.java.server.model.card.GoldCard;
import main.java.server.model.card.ObjectiveCard;
import main.java.server.model.card.ResourceCard;
import main.java.server.model.game.Color;
import main.java.server.model.game.CommonArea;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.player.Hand;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlacementCard;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.model.player.playarea.PlayableGrid;
import main.java.server.model.player.playarea.PlayerArea;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;
import main.java.view.CommandLineInterface;

import java.io.*;
import java.net.Socket;
import java.nio.file.*;
import java.rmi.RemoteException;
import java.util.*;
import java.util.concurrent.TimeUnit;

//FUNCTIONING CLASS CLIENT MAIN RMI non toccare NON Toccare
/**
 * The client main with socket connection
 * */

public class ClientMainTCP<T> {
    /**
     * Boolean to check if it is connected or not
     * */
    private static boolean TCPconnection = true;
    /**
     * Cli associated to the client
     * */
    private static CommandLineInterface cli = new CommandLineInterface();
    /**
     * Nickname that identify uniquely the player
     * */
    private static String nickname;  // identificatore univoco del giocatore
    /**
     * Id that identify uniquely the game
     * */
    private static int id = 0;// identificatore univoco della partita
    /**
     * Game controller associated to the client
     * */
    private static GameControllerInterface gameController;

    private static Scanner s;

    private static SkeletonInterface client;
    /**
     * Server associated to the client
     * */
    private static GameManagerControllerInterface server;

    private static ObjectOutputStream outputStream;

    private static ObjectInputStream inputStream;

    private static Object response;

    /**
     * Generic Constructor
     * */

    public ClientMainTCP() throws RemoteException {
    }

    /**
     * Main
     * */

    public  synchronized static void main(String[] argv) {

        try (Socket socket = new Socket(argv[2], Integer.parseInt(argv[3]));
             Socket heartbeatSocket = new Socket(argv[2], Integer.parseInt(argv[3])+1);
             Socket heartbeatSocket2 = new Socket (argv[2], Integer.parseInt(argv[3])+2)) //LATE CHANGE
        {

            //initialization of variables
            s = new Scanner(System.in);
            client = new SkeletonTCP(heartbeatSocket, heartbeatSocket2 );
            outputStream = new ObjectOutputStream(socket.getOutputStream());
            inputStream = new ObjectInputStream(socket.getInputStream());


            //shows starting screen
            cli.drawStartScreen(0);

            // Wait and clear the screen
            //TimeUnit.SECONDS.sleep(1);
            cli.clear();
            cli.drawStartScreen(1);

            System.out.println("Client: start receiving");

            // Read a line of text from the server
            Date serverDate = (Date) inputStream.readObject();
            System.out.println("Received from server: " + serverDate);

            // Send a response back to the server
            outputStream.writeObject("ok ava");
            outputStream.flush();

            // Uncomment these methods if you have implementations for them
            chooseNickname();

        } catch (Exception e) {
            System.out.println("[System] Server failed: " + e);
            //e.printStackTrace();
        } finally {
            System.out.println("Client demo finished");
        }
    }


    /**
     * Choosing a nickname and setting it:
     * @throws NicknameAlreadyTakenException nickname has already been taken
     * @throws CrashedPlayerReturnException in the case you are crashed:
     * you will be redirected in the current state of the game
     */
    private static void chooseNickname() throws Exception {
        while (true) {
            try {
                System.out.println("Enter Your name and press Enter:");
                nickname = s.nextLine().trim();

                outputStream.writeObject("setNickname");
                outputStream.flush();
                outputStream.writeObject(nickname);
                outputStream.flush();
                handleResponse(inputStream.readObject());
                client.sendConnectionSignal(nickname);
                break;
            } catch (NicknameAlreadyTakenException e) {
                cli.clear();
                cli.drawStartScreen(1);
                System.out.println(e.getMessage());

            } catch (CrashedPlayerReturnException e) {
                System.out.println("Bentornato");


                Player.GameState gameState = getGameState();
                client.sendConnectionSignal(nickname);

                switch (gameState) {
                    case Player.GameState.LOBBY:
                        lobby();
                        return;

                    case Player.GameState.STARTERCARD:

                        setId();
                        setGameController();


                        startercard();
                        return;

                    case Player.GameState.OBJECTIVE:

                        setId();
                        setGameController();

                        objective();
                        return;
                    case Player.GameState.MAINGAME:

                        setId();
                        setGameController();

                        drawPlayingScreen();

                        mainGame();
                        return;

                    case Player.GameState.MIDTURN:

                        setId();
                        setGameController();
                        drawPlayingScreen();

                        mainGame();
                        return;
                    case Player.GameState.ENDED:
                        lobby();
                        return;

                }
                break;
            }


        }

        String msg = nickname + " got connected";
        outputStream.writeObject("send");
        outputStream.flush();
        outputStream.writeObject(msg);
        outputStream.flush();


        lobby();
    }

    /**
     * Handles the lobby for joining or creating a game.
     * This method repeatedly displays the lobby and prompts the user to either join an existing game or create a new one.
     * Depending on the user's input, it processes the request and handles various exceptions that may occur during
     * the operation, such as invalid number format, game being full, or no available games.
     * If the user chooses to join a game, the method requests the list of available games, prompts the user for a game ID,
     * and attempts to join the specified game. If successful, the user is prompted to select a color for the game.
     * If the user chooses to create a new game, the method sends a request to create a game, displays the new game ID,
     * and prompts the user to select a color for the game.
     * After a successful join or create operation, the method sets up the game controller and prepares for the game start.
     * @throws Exception if an unexpected error occurs during the lobby operations
     */
    private static void lobby() throws Exception {
        label:
        while (true) {
            drawLobby();

            System.out.println("!join or !create:");
            String input = s.nextLine().trim();

            switch (input) {
                case "!join":
                    try {

                        drawLobby();
                        //showGames

                        outputStream.writeObject("showGames");//throws NoGamesException
                        outputStream.flush();
                        handleResponse(inputStream.readObject());

                        System.out.println("Insert a game id:");
                        id = Integer.parseInt(s.nextLine().trim());//numberformatexception

                        outputStream.writeObject("joinGame");//nogames, alreadyjoined, gameisfull
                        outputStream.flush();
                        outputStream.writeObject(id);
                        outputStream.flush();
                        outputStream.writeObject(nickname);
                        outputStream.flush();
                        handleResponse(inputStream.readObject());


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
                        outputStream.writeObject("createGame");//nogames, alreadyjoined, gameisfull
                        outputStream.flush();
                        outputStream.writeObject(nickname);
                        outputStream.flush();


                        id = (int) handleResponse(inputStream.readObject());
                        drawLobby();
                        System.out.println("You created a new game. Your game id is: " + id);
                        selectColor(cli, client, nickname, id, s, server);
                    } catch (RemoteException e) {

                    }

                    break label;

                default:
                    System.out.println("Invalid command.");
            }

        }
        setGameController();
        preGame();
    }


    /**
     * Handles the pre-game lobby operations.
     * This method checks if the game has started and, if not, continually displays the lobby status and waits for the
     * host to start the game. It allows the host to start the game and other players to exit the game if desired.
     * If the user is the host, they have the option to start the game. If the user is not the host, they wait for the
     * host to start the game. Users can also exit the current game and return to the lobby.
     * Various exceptions are handled, including cases where the user tries to start the game without being the host or
     * without enough players.
     * @throws Exception if an unexpected error occurs during the pre-game operations
     */
    private static void preGame() throws Exception {

        cicle:

        outputStream.writeObject("isStarted");
        outputStream.flush();
        outputStream.writeObject(id);
        outputStream.flush();

        boolean isStarted = (boolean) handleResponse(inputStream.readObject());

        while (!isStarted) {//todo once it bugged, understand why
            drawLobby();

            outputStream.writeObject("isHost");
            outputStream.flush();
            outputStream.writeObject(id);
            outputStream.flush();
            outputStream.writeObject(nickname);
            outputStream.flush();

            boolean isHost = (boolean) handleResponse(inputStream.readObject());

            if (isHost) {
                System.out.println("!start the game when you are ready");
            } else {
                System.out.println("Waiting for the host to start the game");
            }
            System.out.println("!exit to leave the current game");

            String action = s.nextLine().trim();

            switch (action) {
                case "!start":
                    /** start game */

                    try {
                        outputStream.writeObject("startGame");
                        outputStream.flush();
                        outputStream.writeObject(nickname);
                        outputStream.flush();

                        handleResponse(inputStream.readObject());

                        break;
                    } catch (RemoteException | NotTheHostException | NotEnoughPlayersException |
                             NoPlayersInitializedException e) {
                        System.out.println(e.getMessage());
                        TimeUnit.SECONDS.sleep(3);
                    }
                    break;

                case "!exit":
                    try {

                        outputStream.writeObject("exitGame");
                        outputStream.flush();
                        outputStream.writeObject(id);
                        outputStream.flush();
                        outputStream.writeObject(nickname);
                        outputStream.flush();

                        handleResponse(inputStream.readObject());

                        lobby();
                        return;
                    } catch (GameAlreadyStartedException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    break;

                default:
                    System.out.println("Invalid command.");
            }

            outputStream.writeObject("isStarted");
            outputStream.flush();
            outputStream.writeObject(id);
            outputStream.flush();

            isStarted = (boolean) handleResponse(inputStream.readObject());

        }
        objective();
    }


    /**
     * Handles the selection of an objective card at the beginning of the game.
     * This method displays the player's objective hand and prompts them to select one of the two available objective cards.
     * The player can pick an objective card by entering the corresponding command (!0 or !1).
     * The selected objective card is then sent to the server, and the method proceeds to the next phase of the game.
     * @throws Exception if an unexpected error occurs during the objective card selection process
     */
    private static void objective() throws Exception {
        label:
        while (true) {
            try {
                drawObjectiveHand();
                System.out.println("pick an objective card : !0 or !1");
                String action = s.nextLine().trim();

                switch (action) {
                    case "!0":
                        outputStream.writeObject("chooseObjective");
                        outputStream.writeObject(id);
                        outputStream.writeObject(0);
                        outputStream.writeObject(nickname);
                        outputStream.flush();
                        handleResponse(inputStream.readObject());

                        break label;
                    case "!1":
                        outputStream.writeObject("chooseObjective");
                        outputStream.writeObject(id);
                        outputStream.writeObject(1);
                        outputStream.writeObject(nickname);
                        outputStream.flush();
                        handleResponse(inputStream.readObject());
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
     * Handles the placement of the starter card and draws the starting hand for the player.
     * This method prompts the player to choose a side to place their starter card (front or back).
     * Depending on the player's choice, it sends the corresponding request to the server to place the starter card.
     * After placing the card, the method then sends a request to draw the player's starting hand.
     * Once the starter card is placed and the starting hand is drawn, the method proceeds to the main game phase.
     * @throws Exception if an unexpected error occurs during the starter card placement process
     */
    private synchronized static void startercard() throws Exception {
        try {
            drawPlayingScreen();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        label:
        while (true) {
            try {
                System.out.println("Choose a side to place your starter card : !front or !back");
                String action = s.nextLine().trim();

                switch (action) {
                    case "!front":
                        outputStream.writeObject("startercard");
                        outputStream.writeObject(id);
                        outputStream.writeObject(nickname);
                        outputStream.writeObject(false);
                        outputStream.flush();
                        handleResponse(inputStream.readObject());

                        outputStream.writeObject("drawStartingHand");
                        outputStream.writeObject(id);
                        outputStream.writeObject(nickname);
                        outputStream.flush();
                        handleResponse(inputStream.readObject());

                        break label;
                    case "!back":
                        outputStream.writeObject("startercard");
                        outputStream.writeObject(id);
                        outputStream.writeObject(nickname);
                        outputStream.writeObject(true);
                        outputStream.flush();
                        handleResponse(inputStream.readObject());

                        outputStream.writeObject("drawStartingHand");
                        outputStream.writeObject(id);
                        outputStream.writeObject(nickname);
                        outputStream.flush();
                        handleResponse(inputStream.readObject());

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
        drawPlayingScreen();
        mainGame();
    }


    /**
     * Handles the main game loop.
     * This method continuously processes player commands while the game is in progress. It displays the game screen and
     * waits for user input to perform various actions such as viewing the common area, placing a card, drawing a card,
     * viewing help, or chatting with other players.
     * The method ensures that the correct game state and flags are checked before allowing certain actions. It handles
     * various exceptions that may occur during gameplay.
     * Once the game state is identified as ENDED, it displays the final screen and exits the game.
     * @throws Exception if an unexpected error occurs during the main game operations
     */
    private static void mainGame() throws Exception {

        Player.GameState gameState = getGameState();

        while (gameState != Player.GameState.ENDED) {
            try {
                drawPlayingScreen();
                System.out.println("insert a command (!help to see the command list)");
                String action = s.nextLine().trim();

                switch (action) {
                    case "!commonarea":
                        drawCommonArea();
                        break;
                    case "!playingarea":
                        drawPlayingScreen();
                        break;

                    case "!placecard":
                        drawPlayingScreen();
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
                                            drawPlayingScreen();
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
                                            drawPlayingScreen();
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
                                        } catch (NumberFormatException e) {
                                            System.out.println("input not valid");
                                        }
                                    }

                                    try {

                                        //qui
                                        String placecard = new String();
                                        placecard = "placeCard";
                                        outputStream.flush();
                                        outputStream.writeObject(placecard);
                                        outputStream.flush();
                                        outputStream.writeObject(id);
                                        outputStream.flush();
                                        outputStream.writeObject(index);
                                        outputStream.flush();
                                        outputStream.writeObject(nickname);
                                        outputStream.flush();
                                        outputStream.writeObject(side);
                                        outputStream.flush();
                                        outputStream.writeObject(X);
                                        outputStream.flush();
                                        outputStream.writeObject(Y);

                                        outputStream.flush();
                                        handleResponse(inputStream.readObject());
                                        drawPlayingScreen();

                                        //gameController.placeCard(index, nickname, side, X, Y); //questo stampa
                                        break placecard;
                                    } catch (RuntimeException | NotPlaceableException e) {
                                        System.out.println(e.getMessage());
                                    } catch (GoldCostException e) {
                                        System.out.println(e.getMessage());
                                        break placing;
                                    }
                                }
                                drawPlayingScreen();
                            }
                        }
                        break;

                    case "!draw":
                        drawCommonArea();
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

                                                        outputStream.writeObject("drawCommonCard");
                                                        outputStream.writeObject(id);
                                                        outputStream.writeObject("Resource");
                                                        outputStream.writeObject(input);
                                                        outputStream.writeObject(nickname);

                                                        outputStream.flush();
                                                        handleResponse(inputStream.readObject());
                                                        //gameController.drawCommonCard("Resource", input, nickname); //qui
                                                        break draw;
                                                    } else if (input == 2 || input == 3) {
                                                        outputStream.writeObject("drawCommonCard");
                                                        outputStream.writeObject(id);
                                                        outputStream.writeObject("Gold");
                                                        outputStream.writeObject(input);
                                                        outputStream.writeObject(nickname);

                                                        outputStream.flush();
                                                        handleResponse(inputStream.readObject());
                                                        //gameController.drawCommonCard("Gold", input - 2, nickname); //qui
                                                        break draw;
                                                    } else System.out.println("invalid number");

                                                } catch (NumberFormatException e) {
                                                    System.out.println("Pick a valid number");
                                                }
                                            }

                                        } catch (IndexOutOfBoundsException e) {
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

                                                        outputStream.writeObject("drawDeckCard");
                                                        outputStream.writeObject(id);
                                                        outputStream.writeObject("resource");
                                                        outputStream.writeObject(nickname);

                                                        outputStream.flush();
                                                        handleResponse(inputStream.readObject());
                                                        //gameController.drawDeckCard("resource", nickname); //qui
                                                        break draw;
                                                    case "gold":

                                                        outputStream.writeObject("drawDeckCard");
                                                        outputStream.writeObject(id);
                                                        outputStream.writeObject("gold");
                                                        outputStream.writeObject(nickname);

                                                        outputStream.flush();
                                                        handleResponse(inputStream.readObject());
                                                        //gameController.drawDeckCard("gold", nickname); //qui
                                                        break draw;
                                                    default:
                                                        System.out.println("Invalid choice");
                                                        break;
                                                }
                                            }
                                        } catch (DeckIsFinishedException e) {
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
                        while (true) {
                            String input = s.nextLine().trim();
                            switch (input) {
                                case "!back":
                                    drawPlayingScreen();
                                    break help;
                                default:
                                    System.out.println("Invalid command.");
                            }
                        }
                        break;
                    case "!rules":

                        cli.clear();
                        cli.drawCommands(7);
                        rules:
                        while (true) {
                            System.out.println("!back to return to the game");

                            String input = s.nextLine().trim();
                            switch (input) {
                                case "!back":
                                    drawPlayingScreen();
                                    break rules;
                                default:
                                    System.out.println("Invalid command.");
                            }
                        }
                        break;

                    case "!chat":
                        try {

                            Thread filewatcher = startFileWatcher("main/resources/chat");

                            outputStream.writeObject("refreshChat");
                            outputStream.writeObject(id);
                            outputStream.writeObject(nickname);
                            outputStream.flush();
                            handleResponse(inputStream.readObject());

                            chat:
                            while (true){
                               // client.refreshChat();

                                String input = s.nextLine().trim();



                                switch (input){
                                    case "!back":
                                        filewatcher.interrupt();

                                        break chat;

                                    default:
                                        outputStream.writeObject("messageToChat");
                                        outputStream.writeObject(id);
                                        outputStream.writeObject(input);
                                        outputStream.writeObject(nickname);
                                        outputStream.flush();
                                        handleResponse(inputStream.readObject());

                                        outputStream.writeObject("messageToChat");
                                        outputStream.writeObject(id);
                                        outputStream.writeObject("");
                                        outputStream.writeObject("");
                                        outputStream.flush();
                                        handleResponse(inputStream.readObject());


                                        //gameController.messageToChat(input, nickname);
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

            gameState = getGameState();

        }
        try {
            Game game = findGameById(id);
            cli.drawFinalScreen(game);
            System.out.println("gioco finito");

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }


    }

    /**
     * Starts a file watcher thread that monitors changes to a specified file and updates the chat display when the file is modified.
     * This method sets up a {@link WatchService} to monitor the specified file path for modification events.
     * When a modification event is detected, the chat display is updated by calling {@code client.drawChat(chat)}.
     * The file watcher runs on a separate daemon thread to avoid blocking the main program flow.
     * @param filePath the path of the file to be monitored for changes
     * @return the file watcher thread, or {@code null} if an I/O error occurs while setting up the watch service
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
            return null;
        }

    }
    private static void getGameNotifier(String nickname){

    }

    /**
     * Sets the color for a player in the game.
     * This method sends a request to the server to set the color for a specified player. The allowed colors are "blue",
     * "red", "yellow", "green", and "black". If the provided color is not valid, an {@link InvalidColorException} is thrown.
     * @param id       the game ID
     * @param nickname the player's nickname
     * @param color    the color to be set for the player
     * @throws InvalidColorException if the provided color is not one of the allowed colors
     * @throws Exception             if an error occurs during communication with the server
     */
    private static void setColor(int id, String nickname, String color) throws Exception {
        if (color.equalsIgnoreCase("blue") || color.equalsIgnoreCase("red") || color.equalsIgnoreCase("yellow") || color.equalsIgnoreCase("green") || color.equalsIgnoreCase("black")) {
            outputStream.writeObject("setColor");
            outputStream.flush();
            outputStream.writeObject(id);
            outputStream.flush();
            outputStream.writeObject(nickname);
            outputStream.flush();
            outputStream.writeObject(color);
            outputStream.flush();

            outputStream.writeObject(nickname);
            outputStream.flush();

            handleResponse(inputStream.readObject());

        } else {
            throw new InvalidColorException("Invalid color.");
        }

    }

    /**
     * Allows the player to select a color for their character in the game.
     * This method repeatedly prompts the player to pick a color from the available options and sends a request to the
     * server to set the chosen color. The available colors are "blue", "red", "yellow", "green", and "black". If the
     * selected color is invalid, an {@link InvalidColorException} is thrown. The method exits if the game state changes
     * to {@link Player.GameState#OBJECTIVE}.
     * @param cli      the command line interface used to interact with the player
     * @param client   the client interface for communicating with the server
     * @param nickname the player's nickname
     * @param id       the game ID
     * @param s        the scanner used for input
     * @param server   the game manager controller interface
     * @throws Exception if an error occurs during communication with the server or if an invalid color is selected
     */
    private synchronized static void selectColor(CommandLineInterface cli, SkeletonInterface client, String nickname, int id, Scanner s, GameManagerControllerInterface server) throws Exception {
        while (true) {
            try {
                System.out.println("Pick a color:");

                outputStream.writeObject("showColors");
                outputStream.flush();
                outputStream.writeObject(id);
                outputStream.flush();
                System.out.println((String) handleResponse(inputStream.readObject()));

                String color = s.nextLine().trim();

                if (getGameState().equals(Player.GameState.OBJECTIVE)) return;

                if (color.equalsIgnoreCase("blue") || color.equalsIgnoreCase("red") || color.equalsIgnoreCase("yellow") || color.equalsIgnoreCase("green") || color.equalsIgnoreCase("black")) {
                    outputStream.writeObject("setColor");
                    outputStream.flush();
                    outputStream.writeObject(id);
                    outputStream.flush();
                    outputStream.writeObject(nickname);
                    outputStream.flush();
                    outputStream.writeObject(color);
                    outputStream.flush();

                    outputStream.writeObject(nickname);
                    outputStream.flush();

                    handleResponse(inputStream.readObject());

                } else {
                    throw new InvalidColorException("Invalid color.");
                }
                break;

            } catch (Exception e) {
                drawLobby();
                //e.printStackTrace();
                System.out.println(e.getMessage());
            }

        }


    }

    /**
     * Handles the response received from the server.
     * If the response is an instance of {@link Exception}, it prints the exception message,
     * rethrows the exception preserving its original stack trace, and throws the rethrown
     * exception. If the exception message is {@code null}, it sets the message to "null".
     * If the response is not an exception, it returns the response object.
     * @param response the response object received from the server
     * @return the response object if it's not an exception
     * @throws Exception if the response is an exception, rethrown with preserved stack trace
     */
    private synchronized static Object handleResponse(Object response) throws Exception {

        if (response instanceof Exception receivedException) {

            System.out.println("Received exception from server: " + receivedException.getMessage());

            // Get the class of the received exception
            Class<? extends Exception> exceptionClass = receivedException.getClass();

            // Create a new instance of the received exception class and with the same message

            Exception rethrownException;
            if (receivedException.getMessage() != null) {
                rethrownException = exceptionClass.getDeclaredConstructor(String.class)
                        .newInstance(receivedException.getMessage());
            } else {
                rethrownException = exceptionClass.getDeclaredConstructor(String.class)
                        .newInstance("null");
            }

            // Preserve original stack trace
            rethrownException.initCause(receivedException);
            throw rethrownException;

        } else {
            //received object is not an exception, so we return it
            return response;
        }
    }

    /**
     * Setters and getters
     * */

    private synchronized static void setId() throws Exception {
        outputStream.writeObject("getGameIdFromNickname");
        outputStream.flush();
        outputStream.writeObject(nickname);
        outputStream.flush();
        id = (int) handleResponse(inputStream.readObject());

    }

    private synchronized static void setGameController() throws Exception {
        outputStream.writeObject("findGameControllerByGameId");
        outputStream.flush();
        outputStream.writeObject(id);
        outputStream.flush();
        gameController = (GameControllerInterface) handleResponse(inputStream.readObject());

    }

    private synchronized static Player.GameState getGameState() throws Exception {

        Player player = findPlayerByNickname(nickname);;
        return player.getGameState();

    }

    /**
     * Retrieves a player's information from the server based on the provided nickname.
     * @param nick the nickname of the player to search for
     * @return the Player object containing the player's details
     * @throws Exception if there are any issues during the retrieval process
     */
    private static Player findPlayerByNickname(String nick) throws Exception {
        outputStream.writeObject("findPlayerByNickname");
        outputStream.flush();
        outputStream.writeObject(nick);
        outputStream.flush();

        Hand<PlayableCard> hand = new Hand<>(50);
        Hand<ObjectiveCard> oh = new Hand<>(50);


        Color color = (Color) handleResponse(inputStream.readObject());
        Player.GameState gs = (Player.GameState) handleResponse(inputStream.readObject());

        PlacementCard[][] placement = new PlacementCard[100][100];
        boolean[][] isside = new boolean[100][100];

        for(int i=0; i<99;i++){
            for(int j=0; j<99;j++){
                placement[i][j] = (PlacementCard) handleResponse(inputStream.readObject());
                isside[i][j] = (boolean) handleResponse(inputStream.readObject());
            }
        }
        PlayableCard[][] grid = (PlayableCard[][]) handleResponse(inputStream.readObject());
        PlayableCard origin = (PlayableCard) handleResponse(inputStream.readObject());

        PlayableGrid pg = (PlayableGrid) handleResponse(inputStream.readObject());

        PlayerArea pa = (PlayerArea) handleResponse(inputStream.readObject());

        for(int i=0; i<99;i++){
            for(int j=0; j<99;j++){
                if(placement[i][j]!=null) {
                    grid[i][j].setPlacement(placement[i][j]);
                    grid[i][j].getPlayingCard().setSide(isside[i][j]);
                }
            }
        }
        boolean handside;
        PlayableCard pcard;
        pg.setGrid(grid);
        pg.setOrigin1(origin);
        pa.setGridOfCards(pg);
        int handSize = (Integer) handleResponse(inputStream.readObject());
        for(int i=0; i<handSize; i++){
            handside = (boolean) handleResponse(inputStream.readObject());
            pcard = (PlayableCard) handleResponse(inputStream.readObject());
            pcard.getPlayingCard().setSide(handside);
            hand.putCard(pcard);
        }
        int objSize = (Integer) handleResponse(inputStream.readObject());
        for(int i=0; i<objSize;i++){
            oh.putCard((ObjectiveCard) handleResponse(inputStream.readObject()));
        }
        CommonArea ca = (CommonArea) handleResponse(inputStream.readObject());
        int score = (int) handleResponse(inputStream.readObject());
        Player player = (Player) handleResponse(inputStream.readObject());

        player.getPlayerArea().setScore(score);
        player.setColor(color);
        player.setGameState(gs);
        player.setPlayerArea(pa);
        player.setHand(hand);
        player.setSecretObjective(oh);
        player.setCommonArea(ca);

        return player;
    }

    /**
     * Draws the playing screen
     * */
    synchronized static void drawPlayingScreen() throws Exception {
        cli.clear();
        Player player = findPlayerByNickname(nickname);

        Game game = findGameById(id);


        client.drawPlayingScreen(player, game);

    }

    /**
     * Draws the lobby screen based on the current state received from the server.
     * This method updates the CLI with lobby information retrieved from the server.
     * @throws Exception if there are any issues during the communication with the server
     */
    static  void drawLobby() throws Exception {

        //TODO AGGIORNARE DA GETGAMEMANAGER IN GUI SOCKET!!!
        cli.clear();
        outputStream.writeObject("drawLobby");
        outputStream.flush();
        GameManager gameManager = new GameManager();
        ArrayList<Game> games = new ArrayList<>();
        ArrayList<Integer> ids = new ArrayList<>();

        int gamesize = (int) handleResponse(inputStream.readObject());
        for(int i=0;i<gamesize;i++){
            ids.add((int)handleResponse(inputStream.readObject()));
        }

        HashMap<Player, Game> selectedGame = new HashMap<>();
        HashMap<GameControllerInterface, Game> gameControllerGameMap = new HashMap<>();

        if(gamesize!=0) {
            selectedGame = (HashMap<Player, Game>) handleResponse(inputStream.readObject());
            gameControllerGameMap = (HashMap<GameControllerInterface, Game>) handleResponse(inputStream.readObject());
            gameManager = (GameManager) handleResponse(inputStream.readObject());
        }
        gameManager.setSelectedGame(selectedGame);
        gameManager.setGameControllerGameMap(gameControllerGameMap);
        for(int i=0;i<gamesize;i++){
            games.add(findGameById(ids.get(i)));
        }
        gameManager.setGames(games);
        client.drawLobby(gameManager, 2);

    }

    /**
     * Draws Objective hand
     * @throws Exception
     * */
    private static synchronized void drawObjectiveHand() throws Exception {
        cli.clear();
        Player player = findPlayerByNickname(nickname);
        cli.drawObjectiveHand(player);
    }

    /**
     * Draws Common area
     * @throws Exception*/
    private synchronized static void drawCommonArea() throws Exception {

        cli.clear();
        Player player = findPlayerByNickname(nickname);


        Game game = findGameById(id);

        client.drawCommonArea(game, player);
    }


    private synchronized static void drawchat() throws Exception{

    }

    /**
     * Getter of Game Manager
     * @throws Exception
     * */
    private static GameManager getGameManager() throws Exception {
        outputStream.writeObject("drawLobby");
        outputStream.flush();
        GameManager gameManager = new GameManager();
        ArrayList<Game> games = new ArrayList<>();
        ArrayList<Integer> ids = new ArrayList<>();

        int gamesize = (int) handleResponse(inputStream.readObject());
        for(int i=0;i<gamesize;i++){
            ids.add((int)handleResponse(inputStream.readObject()));
        }

        HashMap<Player, Game> selectedGame = new HashMap<>();
        HashMap<GameControllerInterface, Game> gameControllerGameMap = new HashMap<>();

        if(gamesize!=0) {
            selectedGame = (HashMap<Player, Game>) handleResponse(inputStream.readObject());
            gameControllerGameMap = (HashMap<GameControllerInterface, Game>) handleResponse(inputStream.readObject());
            gameManager = (GameManager) handleResponse(inputStream.readObject());
        }
        gameManager.setSelectedGame(selectedGame);
        gameManager.setGameControllerGameMap(gameControllerGameMap);
        for(int i=0;i<gamesize;i++){
            games.add(findGameById(ids.get(i)));
        }
        gameManager.setGames(games);
        return gameManager;
    }

    /**
     * Retrieves a Game object from the server based on the provided ID.
     * @param idd the ID of the game to retrieve
     * @return the Game object corresponding to the given ID
     * @throws Exception if there are any issues during the communication with the server
     */
    private static Game findGameById(int idd) throws Exception {
        outputStream.writeObject("findGameById");
        outputStream.flush();
        outputStream.writeObject(idd);
        outputStream.flush();
        ArrayList<ResourceCard> rc = new ArrayList<>();
        ArrayList<GoldCard> gc = new ArrayList<>();
        ArrayList<ObjectiveCard> oc = new ArrayList<>();
        ArrayList<Player> players = new ArrayList<>();
        ArrayList<String> nicks = new ArrayList<>();

        int rcsize = (int) handleResponse(inputStream.readObject());
        for(int i=0; i<rcsize;i++){
            rc.add((ResourceCard) handleResponse(inputStream.readObject()));
        }
        int gcsize = (int) handleResponse(inputStream.readObject());
        for(int i=0; i<gcsize;i++){
            gc.add((GoldCard) handleResponse(inputStream.readObject()));
        }
        int ocsize = (int) handleResponse(inputStream.readObject());
        for(int i=0; i<ocsize;i++){
            oc.add((ObjectiveCard) handleResponse(inputStream.readObject()));
        }



        CommonArea ca = (CommonArea) handleResponse(inputStream.readObject());
        Game game = (Game) handleResponse(inputStream.readObject());

        int psize = (int) handleResponse(inputStream.readObject());


        for(int i=0; i<psize;i++){
            nicks.add((String) handleResponse(inputStream.readObject()));
        }

        for(int i=0; i<psize;i++){
            players.add(findPlayerByNickname(nicks.get(i)));
        }

        ca.setCommonResourceCards(rc); ca.setCommonGoldCards(gc); ca.setCommonObjectiveCards(oc);
        game.setCommonArea(ca);

        game.setPlayers(players);
        return game;
    }




}


