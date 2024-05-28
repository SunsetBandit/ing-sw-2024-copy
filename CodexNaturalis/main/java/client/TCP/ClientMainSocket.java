package main.java.client.TCP;

import main.java.Exceptions.*;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;
import main.java.view.CommandLineInterface;

import java.io.*;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.Date;
import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

//FUNCTIONING CLASS CLIENT MAIN RMI non toccare NON Toccare
public class ClientMainSocket {
    private static boolean TCPconnection = true;
    private static CommandLineInterface cli = new CommandLineInterface();
    private static String nickname;  // identificatore univoco del giocatore
    private static int id = 0;// identificatore univoco della partita
    private static GameControllerInterface gameController;
    private static Scanner s;
    private static SkeletonInterface client;
    private static GameManagerControllerInterface server;
    private static ObjectOutputStream outputStream;
    private static ObjectInputStream inputStream;
    private static Object response;

    public ClientMainSocket() throws RemoteException {
    }

    public static void main(String[] argv) {
        try (Socket socket = new Socket("127.0.0.1", 5090);
             Socket heartbeatSocket = new Socket("127.0.0.1", 5091)) {

            //initialization of variables
            s = new Scanner(System.in);
            client = new SkeletonTCP(heartbeatSocket);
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
            // lobby();
            // objective();
            // startercard();
            // mainGame();

        } catch (Exception e) {
            System.out.println("[System] Server failed: " + e);
            e.printStackTrace();
        } finally {
            System.out.println("Client demo finished");
        }
    }


    /**
     * Choosing a nickname:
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

        // message print on the server
        String msg = nickname + " got connected";
        outputStream.writeObject("send");
        outputStream.flush();
        outputStream.writeObject(msg);
        outputStream.flush();


        lobby();
    }

    /**
     * Lobby loop:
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

                        handleResponse(inputStream.readObject());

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
     * First turn:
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


    private static void startercard() throws Exception {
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
     * Main game loop:
     */

    private static void mainGame() throws Exception {

        Player.GameState gameState = getGameState();

        while (gameState != Player.GameState.ENDED) {
            try {
                System.out.println("insert a command");
                String action = s.nextLine().trim();

                switch (action) {
                    case "!commonarea":
                        drawCommonArea();
                        break;
                    case "!playingarea":
                        drawPlayingScreen();
                        break;
                    case "!chat":
                        try {
                            File chat = new File("main/resources/chat");

                            //todo MI SONO FERMATO QUA

                            client.drawChat(chat);
                        } catch (IOException e) {
                            throw new IOException("Cannot open chat file.");
                        }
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
                                        } catch (NumberFormatException e) {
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
                                    client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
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
                            String input = s.nextLine().trim();
                            switch (input) {
                                case "!back":
                                    client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));
                                    break rules;
                                default:
                                    System.out.println("Invalid command.");
                            }
                        }
                        break;
                    default: //todo: write in the chat
                        break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            outputStream.writeObject("getGameState");
            outputStream.flush();
            outputStream.writeObject(nickname);
            outputStream.flush();

            gameState = (Player.GameState) handleResponse(inputStream.readObject());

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


    private static void selectColor(CommandLineInterface cli, SkeletonInterface client, String nickname, int id, Scanner s, GameManagerControllerInterface server) throws Exception {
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
                    handleResponse(inputStream.readObject());

                    server.setColor(id, nickname, color);
                } else {
                    throw new InvalidColorException("Invalid color.");
                }
                break;

            } catch (Exception e) {
                drawLobby();
                System.out.println(e.getMessage());
            }

        }


    }

    private static Object handleResponse(Object response) throws Exception {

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

    private static void setId() throws Exception {
        outputStream.writeObject("getGameIdFromNickname");
        outputStream.flush();
        outputStream.writeObject(nickname);
        outputStream.flush();
        id = (int) handleResponse(inputStream.readObject());

    }

    private static void setGameController() throws Exception {
        outputStream.writeObject("findGameControllerByGameId");
        outputStream.flush();
        outputStream.writeObject(id);
        outputStream.flush();
        gameController = (GameControllerInterface) handleResponse(inputStream.readObject());

    }

    private static Player.GameState getGameState() throws Exception {
        outputStream.writeObject("getGameState");
        outputStream.flush();
        outputStream.writeObject(nickname);
        outputStream.flush();
        return (Player.GameState) handleResponse(inputStream.readObject());

    }

    private static void drawPlayingScreen() throws Exception {
        cli.clear();
        outputStream.writeObject("findPlayerByNickname");
        outputStream.flush();
        outputStream.writeObject(nickname);
        outputStream.flush();
        Player player = (Player) handleResponse(inputStream.readObject());

        outputStream.writeObject("findGameById");
        outputStream.flush();
        outputStream.writeObject(id);
        outputStream.flush();
        Game game = (Game) handleResponse(inputStream.readObject());


        client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(id));

    }

    private static void drawLobby() throws Exception {
        cli.clear();
        outputStream.writeObject("drawLobby");
        outputStream.flush();
        client.drawLobby((GameManager) handleResponse(inputStream.readObject()), 2);

    }

    private static void drawObjectiveHand() throws Exception {
        cli.clear();
        outputStream.writeObject("findPlayerByNickname");
        outputStream.flush();
        outputStream.writeObject(nickname);
        outputStream.flush();
        Player player = (Player) handleResponse(inputStream.readObject());

        cli.drawObjectiveHand(server.getGameManager().findPlayerByNickname(nickname));
    }

    private static void drawCommonArea() throws Exception {

        cli.clear();

        outputStream.writeObject("findGameById");
        outputStream.flush();
        outputStream.writeObject(id);
        outputStream.flush();
        Game game = (Game) handleResponse(inputStream.readObject());

        outputStream.writeObject("findPlayerByNickname");
        outputStream.flush();
        outputStream.writeObject(nickname);
        outputStream.flush();
        Player player = (Player) handleResponse(inputStream.readObject());

        client.drawCommonArea(server.getGameManager().findGameById(id), server.getGameManager().findPlayerByNickname(nickname));
    }


    private static void drawchat() throws Exception{

    }

}


