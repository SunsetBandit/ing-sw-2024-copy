package main.java.view;

import com.google.gson.Gson;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import main.java.Exceptions.*;
import main.java.client.RMI.Skeleton;
import main.java.server.model.card.GoldCard;
import main.java.server.model.card.ObjectiveCard;
import main.java.server.model.card.ResourceCard;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.game.managecards.Deck;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.model.player.playarea.PlayableGrid;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.nio.file.*;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;


/** This graphical user interface is made in JavaFX.*/
public class GUI extends Application {


    /** Globals used to make some processes easier.*/
    public GameManager gameManager;
    ObservableList<String> gameNames = FXCollections.observableArrayList();
    static Registry registry;
    static SkeletonInterface client;
    static GameManagerControllerInterface server;
    static GameControllerInterface gameController;
    String CHAT_FILE = "main/resources/chat";
    final String SYSTEM_CHAT = "main/resources/systemchat";
    TextArea chatArea = new TextArea();
    TextArea chatArea1 = new TextArea();
    ScrollPane scrollGrid = new ScrollPane();
    Circle tokenRed = new Circle(30, Color.RED);
    Circle tokenBlue = new Circle(30, Color.BLUE);
    Circle tokenGreen = new Circle(30, Color.GREEN);
    Circle tokenYellow = new Circle(30, Color.YELLOW);
    Pane scoreBoardPane = new Pane();





    ArrayList<Game> games;

    public GUI() throws RemoteException, NotBoundException {
    }

    public static void main(String[] args) {
        launch(args);
    }

    /** The GUI starts here where we set up the connection.
     * @param primaryStage the main stage to show*/
    @Override
    public void start(Stage primaryStage) throws NoGamesException, InterruptedException, IOException, DeckIsFinishedException, PlayerUndefinedException, NotPlaceableException {
            Parameters params = getParameters();
            List<String> args = params.getRaw();
            String serverIp = args.get(2);
            int port = Integer.parseInt(args.get(3));
            try {
                registry = LocateRegistry.getRegistry(serverIp, port);
                server = (GameManagerControllerInterface) registry.lookup("GameManager");
                client = new Skeleton(server);
            } catch (RemoteException | NotBoundException e) {
                System.out.println("[System]: Cannot connect to server.");
                System.exit(1);
            }

        primaryStage.setFullScreen(true);
        primaryStage.setTitle("Login");
        LoginWindow loginWindow = new LoginWindow(primaryStage);
        loginWindow.setFullScreen(true);
        loginWindow.setAlwaysOnTop(true);
        loginWindow.show();


    }

    /** Unused, originally used to get the host name of a game*/
    public static String getSubstringBeforeApostrophe(String input) {
        int index = input.indexOf('\'');
        if (index != -1) {
            return input.substring(0, index);
        }
        return input;
    }

    /** The lobby. This screen contains the list of all available games and the player can create, exit or start one.*/
    public class Lobby extends Stage {
        String nickname;

        /**
         * Constructs a Lobby instance.
         *
         * @param stage the stage to show
         * @param nickname the nickname of the client
         * @throws RemoteException if a remote exception occurs
         * @throws InterruptedException if the thread is interrupted
         */
        public Lobby(Stage stage, String nickname) throws RemoteException, InterruptedException {
            AtomicInteger id = new AtomicInteger();
            id.set(-1);

            this.nickname = nickname;
            ListView<String> gameListView = new ListView<>(gameNames);
            gameListView.setCellFactory(param -> {
                TextFieldListCell<String> cell = new TextFieldListCell<>();
                cell.setStyle("-fx-text-fill: black; -fx-alignment: center;");
                return cell;
            });


            // Create root layout and set its size
            VBox root = new VBox();
            double originalWidth = 700;
            double originalHeight = 900;
            double aspectRatio = originalWidth / originalHeight;

            gameManager = server.getGameManager();
            //gameNames.add(gameManager.toString());

            Button createButton = new Button("Create Game");
            Button exitButton = new Button("Exit Game");
            exitButton.setDisable(true);
            Button startButton = new Button("Start Game");

            EventHandler<ActionEvent> exitButtonHandler = event -> {
                System.out.println("Button exit clicked!");
                try {
                    server.exitGame(id.intValue(), nickname);
                    id.set(-1);
                    createButton.setDisable(false);
                    exitButton.setDisable(true);
                    System.out.println(id);
                } catch (RemoteException | GameAlreadyStartedException e) {
                    System.out.println(e.getMessage());
                }
            };

            EventHandler<ActionEvent> createButtonHandler = event -> {
                System.out.println("Button create clicked!");
                try {
                    int selectedId = server.createGame(nickname);
                    id.set(selectedId);
                    gameController = server.getGameManager().findGameControllerByGameId(id.intValue());

                    ColorChooserWindow colorChooser = new ColorChooserWindow(stage, nickname, selectedId);
                    colorChooser.show();
                    createButton.setDisable(true);
                    exitButton.setDisable(false);
                    System.out.println(id);
                } catch (RemoteException e) {
                    System.out.println(e.getMessage());
                }
            };


            EventHandler<ActionEvent> startButtonHandler = event -> {
                System.out.println("Button start clicked!");
                try {
                    startButton.setDisable(true);
                    server.startGame(nickname);
                    gameController.createChatFile(); //new
                    CHAT_FILE = "main/resources/chats/" + "/" + id + "/"+nickname;

                } catch (RemoteException | NotTheHostException | NotEnoughPlayersException |
                         NoPlayersInitializedException | NullPointerException e) {
                    startButton.setDisable(false);
                    System.out.println(e.getMessage());
                    e.printStackTrace();
                }
            };


            createButton.setOnAction(createButtonHandler);
            startButton.setOnAction(startButtonHandler);
            exitButton.setOnAction(exitButtonHandler);

            Thread thread = new Thread(() -> {
                label:
                while (true) {
                    try {
                        if (server.getGameManager().findGameById(id.intValue()) != null) {
                            try {
                                if (server.getGameManager().findGameById(id.intValue()).isStarted()) {
                                    Platform.runLater(() -> {
                                        try {
                                            gameController = server.getGameManager().findGameControllerByGameId(id.intValue());
                                        } catch (RemoteException e) {
                                            throw new RuntimeException(e);
                                        }
                                        Stage mainGameStage = new Stage();
                                        mainGameStage.setFullScreen(true);
                                        mainGameStage.setTitle("Codex Naturalis");
                                        try {
                                            MainGame mainGame = new MainGame(mainGameStage, nickname);
                                            stage.close();
                                        } catch (DeckIsFinishedException | RemoteException | PlayerUndefinedException |
                                                 NotPlaceableException e) {
                                            throw new RuntimeException(e);
                                        }
                                    });
                                    break label;
                                }
                            } catch (RemoteException e) {
                                throw new RuntimeException(e);
                            }
                            try {
                                Thread.sleep(1000);
                            } catch (InterruptedException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }
                }
            });

            thread.setDaemon(true);
            thread.start();

            HBox hbox = new HBox();
            hbox.getChildren().addAll(createButton, exitButton, startButton);
            hbox.setSpacing(10);
            hbox.setAlignment(Pos.CENTER);

            gameListView.setOnMouseClicked(event -> {
                String selectedItem = gameListView.getSelectionModel().getSelectedItem();
                if (selectedItem != null) {
                    if (id.intValue() == -1) {
                        String host = getSubstringBeforeApostrophe(selectedItem);
                        System.out.println("Selected game: " + host);
                        Platform.runLater(() -> {
                            try {
                                int selectedID = server.getGameIdFromNickname(host);
                                ColorChooserWindow colorChooser = new ColorChooserWindow(stage, nickname, selectedID);
                                colorChooser.show();
                                server.joinGame(selectedID, nickname);
                                gameController = server.getGameManager().findGameControllerByGameId(id.intValue());
                                id.set(server.getGameIdFromNickname(host));
                                createButton.setDisable(true);
                                exitButton.setDisable(false);
                                System.out.println(id);
                            } catch (AlreadyJoinedException | GameIsFullException | RemoteException | NoGamesException |
                                     GameAlreadyStartedException | NullPointerException e) {
                                System.out.println(e.getMessage());
                                e.printStackTrace();
                            }
                        });
                    } else {
                        System.out.println("You already joined a game.");
                        System.out.println(id);
                    }
                } else {
                    System.out.println("Select a valid game.");
                    System.out.println(id);
                }
            });
            Screen screen = Screen.getPrimary();
            Rectangle2D screenBounds = screen.getBounds();
            // Setting the background for VBox to an ancient paper scroll image
            Image scrollImage = new Image("scroll (2).png");
            double screenWidth = screenBounds.getWidth();
            double screenHeight = screenBounds.getHeight() - 100;

// Calculate the aspect ratio
            double aspectRatio1 = 700.0 / 900.0;

// Calculate the width and height of the scroll image based on the screen size
            double imageWidth, imageHeight;
            if (screenWidth / screenHeight > aspectRatio1) {
                imageHeight = screenHeight;
                imageWidth = imageHeight * aspectRatio1;
            } else {
                imageWidth = screenWidth;
                imageHeight = imageWidth / aspectRatio1;
            }
            BackgroundSize scrollBackgroundSize = new BackgroundSize(imageWidth, imageHeight, false, false, false, false);
            BackgroundImage scrollBackground = new BackgroundImage(scrollImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, scrollBackgroundSize);
            Background scrollBg = new Background(scrollBackground);
            root.setBackground(scrollBg);

            // Setting the game list view to be transparent
            gameListView.setStyle("-fx-background-color: transparent; -fx-control-inner-background: transparent; -fx-font-size: 25px; -fx-text-fill: black;");
            gameListView.setMaxWidth(400); // Set a max width to keep it from stretching too wide
            gameListView.setTranslateY(50);
            // Center the ListView in the VBox
            VBox.setVgrow(gameListView, Priority.ALWAYS);
            VBox.setMargin(gameListView, new Insets(20, 0, 20, 0));
            gameListView.setMaxHeight(400); // Set max height to ensure it fits within the scroll
            gameListView.setPrefHeight(400);

            // Adjust HBox (button container) height
            hbox.setPrefHeight(100);

            // Add elements to the VBox
            root.getChildren().addAll(gameListView, hbox);
            root.setAlignment(Pos.CENTER);

            // Set up the scene
            StackPane mainPane = new StackPane();
            mainPane.getChildren().add(root);

            // Load the background image
            Image backgroundImage = new Image("spruce-plank.png");

            // Set the background image as the background of the mainPane
            BackgroundImage background = new BackgroundImage(backgroundImage,
                    BackgroundRepeat.REPEAT, BackgroundRepeat.REPEAT, BackgroundPosition.CENTER,
                    BackgroundSize.DEFAULT);
            mainPane.setBackground(new Background(background));

            Scene lobby = new Scene(mainPane);
            // Bind the size of the mainPane to the size of the stage
            mainPane.prefWidthProperty().bind(stage.widthProperty());
            mainPane.prefHeightProperty().bind(stage.heightProperty());


            lobby.widthProperty().addListener((obs, oldVal, newVal) -> {
                double newWidth = newVal.doubleValue();
                double newHeight = newWidth / aspectRatio;
                if (newHeight > mainPane.getHeight()) {
                    newHeight = mainPane.getHeight();
                    newWidth = newHeight * aspectRatio;
                }
                root.setPrefSize(newWidth, newHeight);
            });

            lobby.heightProperty().addListener((obs, oldVal, newVal) -> {
                double newHeight = newVal.doubleValue();
                double newWidth = newHeight * aspectRatio;
                if (newWidth > mainPane.getWidth()) {
                    newWidth = mainPane.getWidth();
                    newHeight = newWidth / aspectRatio;
                }
                root.setPrefSize(newWidth, newHeight);
            });


            stage.setScene(lobby);
            stage.setFullScreen(true);
            stage.setTitle("Game Lobby");
            stage.show();

            gameListUpdater();
        }

        /**
         * Updates the game list view periodically.
         */
        private void gameListUpdater() {
            Thread thread = new Thread(() -> {
                while (true) {
                    try {
                        Platform.runLater(() -> {
                            gameNames.clear();
                            try {
                                ArrayList<Game> games = server.getGameManager().getGames();
                                for (Game game : games) {
                                    Platform.runLater(() -> gameNames.add(game.getHost().getNickname() + "'s game " + game.getPlayers().size() + "/4"));
                                }
                            } catch (NoGamesException e) {
                                games = new ArrayList<>();
                                gameNames.add("Game list is empty.");
                            } catch (RemoteException e) {
                                System.out.println(e.getMessage());
                            }
                        });
                        Thread.sleep(2500);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            });
            thread.setDaemon(true);
            thread.start();
        }

        /**
         * Extracts the substring before the first apostrophe in a string. Used to get the host of a game.
         *
         * @param str the input string
         * @return the substring before the first apostrophe
         */
        private String getSubstringBeforeApostrophe(String str) {
            int index = str.indexOf("'");
            return (index == -1) ? str : str.substring(0, index);
        }
    }

    /**
     * Class to create a color picker dialog. It updates dynamically.
     */
    public class ColorChooserWindow extends Stage {
        String nickname;
        int id;

        /**
         * Constructs a ColorChooserWindow instance.
         *
         * @param owner the owner stage
         * @param nickname the nickname of the client
         * @param id the game ID
         * @throws RemoteException if a remote exception occurs
         */
        public ColorChooserWindow(Stage owner, String nickname, int id) throws RemoteException {
            // Set the owner stage to make it a modal dialog
            initOwner(owner);
            initModality(Modality.APPLICATION_MODAL);
            initStyle(StageStyle.TRANSPARENT); // Use transparent stage style to hide window border
            setAlwaysOnTop(true); // Set the window to always be on top
            setTitle("Color picker");
            this.nickname = nickname;
            this.id = id;
            ArrayList<Button> buttons = new ArrayList<>();
            // Create buttons for each color
            for (main.java.server.model.game.Color c : server.getGameManager().findGameById(id).getAvailableColors()) {
                switch (c) {
                    case RED -> buttons.add(createColorButton(Color.RED, nickname, owner, id));
                    case BLUE -> buttons.add(createColorButton(Color.BLUE, nickname, owner, id));
                    case YELLOW -> buttons.add(createColorButton(Color.YELLOW, nickname, owner, id));
                    case GREEN -> buttons.add(createColorButton(Color.GREEN, nickname, owner, id));
                }
            }

            HBox root = new HBox();
            for (Button b : buttons) {
                root.getChildren().add(b);
            }
            root.setSpacing(10);
            root.setPadding(new Insets(10));

            // Create a transparent rectangle with rounded corners to use as a clip for the window
            Rectangle clip = new Rectangle();
            clip.setArcWidth(10);
            clip.setArcHeight(10);
            clip.widthProperty().bind(root.widthProperty());
            clip.heightProperty().bind(root.heightProperty());

            root.setClip(clip);

            // Set background color and opacity
            root.setStyle("-fx-background-color: rgba(255, 255, 255, 0.8);"); // Set white background with transparency

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT); // Set scene fill to transparent
            setScene(scene);

            // Set position of the stage
            setStagePosition(owner, root);
        }

        /**
         * Used to center the color chooser window.
         *
         * @param owner the owner stage
         * @param root the root HBox
         */

        private void setStagePosition(Stage owner, HBox root) {
            // Get the bounds of the primary screen
            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getVisualBounds();

            // Set the stage coordinates to position it at the bottom of the screen
            double x = bounds.getMaxX() - bounds.getWidth() * 0.5;
            double y = bounds.getMaxY() - bounds.getMaxY() * 0.22; // Adjusted to leave space from the bottom

            setX(x);
            setY(y);

            // Add an event handler to update the x-coordinate after the stage is shown
            setOnShowing(event -> {
                double updatedX = bounds.getMaxX() - bounds.getWidth() * 0.5 - (root.getChildren().size() * 60 + 20) * 0.5;
                setX(updatedX);
            });
        }

        /**
         * Creates a color button.
         *
         * @param color the color for the button
         * @param nickname the nickname of the client
         * @param stage the stage to show
         * @param id the game ID
         * @return the created color button
         */
        private Button createColorButton(Color color, String nickname, Stage stage, int id) {
            Button button = new Button();
            final main.java.server.model.game.Color[] playerColor = new main.java.server.model.game.Color[1];
            button.setStyle("-fx-background-color: " + toRGBCode(color) + ";");
            button.setOnAction(event -> {
                // Handle color selection
                System.out.println("Selected color: " + color);
                if (color.getRed() == 1) {
                    playerColor[0] = main.java.server.model.game.Color.RED;
                } else if (color.getBlue() == 1) {
                    playerColor[0] = main.java.server.model.game.Color.BLUE;
                } else if (color.getGreen() == 0.5019608) {
                    playerColor[0] = main.java.server.model.game.Color.GREEN;
                } else {
                    playerColor[0] = main.java.server.model.game.Color.YELLOW;
                }
                try {
                    server.setColor(id, nickname, playerColor[0].getAbbreviation());
                    close();
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                } catch (PlayerUndefinedException e) {
                    throw new RuntimeException(e);
                } catch (ColorAlreadyTakenException e) {
                    try {
                        ColorChooserWindow colorChooserWindow = new ColorChooserWindow(stage, nickname, id);
                        colorChooserWindow.show();
                        close();
                    } catch (RemoteException ex) {
                        throw new RuntimeException(ex);
                    }
                    close();
                } catch (BlackColorException e) {
                    throw new RuntimeException(e);
                }

            });
            button.setPrefSize(50, 50);
            return button;
        }

        /**
         * Converts a Color object to an RGB code string.
         * Used to find which color the player pressed.
         *
         * @param color the color to convert
         * @return the RGB code string
         */
        // Helper method to convert Color object to RGB code
        private String toRGBCode(Color color) {
            return String.format("#%02X%02X%02X",
                    (int) (color.getRed() * 255),
                    (int) (color.getGreen() * 255),
                    (int) (color.getBlue() * 255));
        }
    }

    private class MainGame extends Stage {
        int selectedCard;
        double cardX, cardY, paneX, paneY;

        public MainGame(Stage stage, String nickname) throws DeckIsFinishedException, RemoteException, PlayerUndefinedException, NotPlaceableException {
            HBox gold, resource, resourceLine, goldLine, playerHand;

            AtomicReference<StackPane> topResource;
            AtomicReference<StackPane> topGold;

            final int[] numCardPlaced = {0};
            double screenX = Screen.getPrimary().getBounds().getWidth();
            double screenY = Screen.getPrimary().getBounds().getHeight();
            // Original dimensions and screen size
            double originalCardWidth = 200;
            double originalCardHeight = 133;
            double originalPaneWidth = 152;
            double originalPaneHeight = 75;
            double originalScreenWidth = 1920; // Full HD width
            double originalScreenHeight = 1080; // Full HD height

            // Get current screen dimensions
            Rectangle2D screenBounds = Screen.getPrimary().getBounds();
            double currentScreenWidth = screenBounds.getWidth();
            double currentScreenHeight = screenBounds.getHeight();

            // Calculate scaling factors
            double widthScalingFactor = currentScreenWidth / originalScreenWidth;
            double heightScalingFactor = currentScreenHeight / originalScreenHeight;

            // Apply the scaling factors to original card dimensions
            cardX = originalCardWidth / widthScalingFactor;
            cardY = originalCardHeight / heightScalingFactor;
            paneX = originalPaneWidth / widthScalingFactor;
            paneY = originalPaneHeight / heightScalingFactor;
            final int GRID_SIZE = 6;

            GridPane grid = new GridPane();
            TabPane tabPane = new TabPane();
            tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
            Tab playerTab = new Tab("Player Area");
            Tab commonTab = new Tab("Common Area");

            tabPane.setStyle("-fx-background-color: transparent; -fx-background: none; -fx-background-image: url('spruce-plank.png'); -fx-background-repeat: repeat; -fx-background-radius: 5px 5px 0 0;");
            playerTab.setStyle("-fx-background-color: transparent; -fx-background: none; -fx-background-image: url('birch-plank.png'); -fx-background-repeat: repeat;");
            commonTab.setStyle("-fx-background-color: transparent; -fx-background: none; -fx-background-image: url('birch-plank.png'); -fx-background-repeat: repeat;");


            playerHand = new HBox();

            goldLine = new HBox();
            resourceLine = new HBox();

            playerHand.setSpacing(5);
            grid.setHgap(5); // Horizontal padding
            grid.setVgap(5); // Vertical padding
            grid.setTranslateX(-screenX / 19);

            playerHand.setAlignment(Pos.CENTER);
            grid.setAlignment(Pos.CENTER);

            // Create a GridPane
            drawGridPane(grid, playerHand, nickname, stage);


            topResource = new AtomicReference<>();
            topGold = new AtomicReference<>();
            gold = new HBox(goldLine);
            resource = new HBox(resourceLine);

            topResource.set(getDeckTop("resource", nickname, gold, resource, playerHand, resourceLine, goldLine, stage));
            topGold.set(getDeckTop("gold", nickname, gold, resource, playerHand, resourceLine, goldLine, stage));

            goldLine.setSpacing(50);
            resourceLine.setSpacing(50);
            gold.setSpacing(50);
            resource.setSpacing(50);


            ImageView scoreBoardView = new ImageView(new Image("scoreboard.jpg"));
            scoreBoardView.setViewOrder(10);

            scoreBoardView.fitHeightProperty().bind(scoreBoardPane.heightProperty());
            scoreBoardView.setPreserveRatio(true);
            scoreBoardPane.getChildren().add(scoreBoardView);

            startSystemFileWatcher(SYSTEM_CHAT, stage);

            tokenRed.setViewOrder(-1);
            tokenBlue.setViewOrder(-2);
            tokenGreen.setViewOrder(-3);
            tokenYellow.setViewOrder(-4);


            tokenRed.translateXProperty().bind(scoreBoardPane.widthProperty().multiply(0.27));
            tokenRed.translateYProperty().bind(scoreBoardPane.heightProperty().multiply(0.925));
            tokenBlue.translateXProperty().bind(scoreBoardPane.widthProperty().multiply(0.27));
            tokenBlue.translateYProperty().bind(scoreBoardPane.heightProperty().multiply(0.92));
            tokenGreen.translateXProperty().bind(scoreBoardPane.widthProperty().multiply(0.27));
            tokenGreen.translateYProperty().bind(scoreBoardPane.heightProperty().multiply(0.915));
            tokenYellow.translateXProperty().bind(scoreBoardPane.widthProperty().multiply(0.27));
            tokenYellow.translateYProperty().bind(scoreBoardPane.heightProperty().multiply(0.91));
            scoreBoardPane.getChildren().addAll(tokenRed, tokenBlue, tokenGreen, tokenYellow);

            ArrayList<Player> players = server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)).getPlayers();
            ArrayList<main.java.server.model.game.Color> presentColors = new ArrayList<>();
            ArrayList<main.java.server.model.game.Color> allColors = new ArrayList<>();
            allColors.add(main.java.server.model.game.Color.RED);
            allColors.add(main.java.server.model.game.Color.BLUE);
            allColors.add(main.java.server.model.game.Color.GREEN);
            allColors.add(main.java.server.model.game.Color.YELLOW);
            for (Player p : players) {
                presentColors.add(p.getColor());
            }
            for (main.java.server.model.game.Color c : allColors) {
                if (!presentColors.contains(c)) {
                    switch (c) {
                        case RED:
                            tokenRed.setOpacity(0);

                            break;
                        case BLUE:
                            tokenBlue.setOpacity(0);

                            break;
                        case YELLOW:
                            tokenYellow.setOpacity(0);

                            break;
                        case GREEN:
                            tokenGreen.setOpacity(0);
                            break;
                    }
                }
            }


            VBox chat = createChat(chatArea, nickname);
            VBox chat1 = createChat(chatArea1, nickname);


            HBox objectiveHand = new HBox();
            objectiveHand.setAlignment(Pos.CENTER);

            objectiveHand.setSpacing(5);
            HBox hand = new HBox(playerHand, objectiveHand);
            hand.setAlignment(Pos.CENTER);
            hand.setSpacing(20);
            if (server.getGameManager().findPlayerByNickname(nickname).getGameState() != Player.GameState.OBJECTIVE) {
                drawHand(playerHand, nickname);
                drawObjectiveHand(objectiveHand, playerHand, nickname);

            } else {
                drawObjectiveHand(objectiveHand, playerHand, nickname);
            }

            drawCommonCards(gold, resource, topGold, topResource, resourceLine, goldLine, nickname, playerHand, stage);

            grid.setPadding(new Insets(80));
            scrollGrid.setContent(grid);
            scrollGrid.setVvalue(1);
            scrollGrid.setStyle("-fx-background-color: transparent; -fx-background: none; -fx-background-image: url('birch-plank.png'); -fx-background-repeat: repeat;");

            scrollGrid.setFitToHeight(true);
            scrollGrid.setFitToWidth(true);
            scrollGrid.setPrefHeight(0.7 * screenY);
            grid.setAlignment(Pos.TOP_CENTER);
            HBox chatHand = new HBox(chat, hand);
            chatHand.setSpacing(screenX / 18);

            VBox commonCards = new VBox(resource, gold, chat1);
            commonCards.setSpacing(50);
            commonCards.setAlignment(Pos.CENTER);
            VBox playerArea = new VBox(scrollGrid, chatHand);
            playerArea.setStyle("-fx-background-color: transparent; -fx-background: none; -fx-background-image: url('spruce-plank.png'); -fx-background-repeat: repeat;");

            HBox commonArea = new HBox(scoreBoardPane, commonCards);
            commonArea.setSpacing(50);
            playerArea.setAlignment(Pos.CENTER);
            playerArea.setFillWidth(true);
            playerArea.setLayoutX(screenX);
            playerArea.setLayoutY(screenY);
            playerTab.setContent(playerArea);
            commonTab.setContent(commonArea);
            tabPane.getTabs().addAll(playerTab, commonTab);
            setupPlayerTabs(tabPane, nickname);
            VBox root = new VBox(tabPane);
            root.setAlignment(Pos.TOP_CENTER);
            Scene scene = new Scene(root, screenX - 200, screenY - 200);
            stage.setScene(scene);
            stage.show();

            Thread checkEndGame = new Thread(() -> {
                while (true) {
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    try {
                        if (server.getGameNotifier(nickname).isFinalScreen()) {
                            Platform.runLater(() -> {
                                Stage resultsStage = new Stage();
                                try {
                                    ResultsScreen resultsScreen = new ResultsScreen(resultsStage, nickname);
                                    stage.close();
                                    close();
                                } catch (RemoteException e) {
                                    throw new RuntimeException(e);
                                }
                            });
                            close();
                        }
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }

                }
            });
            checkEndGame.setDaemon(true);
            checkEndGame.start();
        }

        /**
         * Reads new messages from a specified file and displays the last message in a popup window.
         *
         * @param path  The path to the file containing messages.
         * @param stage The stage on which to display the popup window.
         * @throws IOException If an I/O error occurs reading from the file.
         */
        private void readNewMessages(Path path, Stage stage) throws IOException {
            List<String> lines = Files.readAllLines(path);
            String lastMessage = lines.getLast();
            systemPopup(stage, lastMessage);
        }


        /**
         * Starts a file watcher on a specified file path to monitor for modifications.
         * When a modification is detected, it reads new messages and displays them in a popup window.
         *
         * @param filePath The path of the file to watch.
         * @param stage    The stage on which to display the popup window.
         */
        private void startSystemFileWatcher(String filePath, Stage stage) {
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

                                    readNewMessages(path, stage);
                                }
                            }
                            key.reset();
                        }
                    } catch (InterruptedException | IOException e) {
                        e.printStackTrace();
                    }
                });
                fileWatcherThread.setDaemon(true);
                fileWatcherThread.start();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        /**
         * Displays a system popup message.
         *
         * @param ownerStage The owner stage of the popup.
         * @param message The message to be displayed in the popup.
         */
        private void systemPopup(Stage ownerStage, String message) {
            Label messageLabel = new Label(message);
            messageLabel.setStyle(
                    "-fx-background-color: white; " +
                            "-fx-padding: 10px; " +
                            "-fx-border-color: black; " +
                            "-fx-border-width: 1px; " +
                            "-fx-background-radius: 10px; " +
                            "-fx-border-radius: 10px;" +
                            "-fx-font-size: 20px;"
            );

            StackPane pane = new StackPane(messageLabel);
            pane.setStyle("-fx-background-color: transparent;");

            Stage popupStage = new Stage();
            popupStage.initOwner(ownerStage);
            popupStage.initModality(Modality.NONE);
            popupStage.initStyle(javafx.stage.StageStyle.TRANSPARENT);
            popupStage.setAlwaysOnTop(true);

            Scene scene = new Scene(pane, Color.TRANSPARENT);
            popupStage.setScene(scene);

            popupStage.show();

            Platform.runLater(() -> {
                double x = ownerStage.getX() + (ownerStage.getWidth() - pane.getWidth()) / 2;
                double y = ownerStage.getY() + (ownerStage.getHeight() - pane.getHeight()) / 2;
                popupStage.setX(x);
                popupStage.setY(y);
            });

            FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), pane);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(event -> popupStage.close());

            Timeline delay = new Timeline(new KeyFrame(Duration.seconds(2), e -> fadeOut.play()));
            delay.play();
        }

        /**
         * Sets up player tabs in a TabPane based on the given nickname.
         * Each tab shows the grid of cards of the other players.
         *
         * @param tabPane The TabPane where player tabs will be added.
         * @param nickname The nickname of the player for whom tabs are set up.
         * @throws RemoteException If a remote communication error occurs during tab setup.
         */
        private void setupPlayerTabs(TabPane tabPane, String nickname) throws RemoteException {
            for (Player player : server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)).getPlayers()) {
                if (player.getNickname() != nickname) {
                    GridPane grid = new GridPane();
                    Rectangle2D screenBounds = Screen.getPrimary().getBounds();
                    grid.setTranslateX(-screenBounds.getWidth() / 20);
                    grid.setHgap(5);
                    grid.setVgap(5);
                    grid.setPadding(new Insets(80));
                    grid.setAlignment(Pos.TOP_CENTER);
                    drawOthersGrid(grid, player.getNickname());
                    ScrollPane scrollPane = new ScrollPane(grid);
                    scrollPane.setFitToHeight(true);
                    scrollPane.setFitToWidth(true);
                    Tab playerTab = new Tab(player.getNickname() + "'s area");
                    playerTab.setContent(scrollPane);
                    playerTab.setClosable(false);
                    tabPane.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
                        for (Tab tab : tabPane.getTabs()) {
                            if (tab.getText().matches(".*'s area")) {
                                try {
                                    drawOthersGrid(grid, player.getNickname());
                                } catch (RemoteException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                        }
                    });
                    playerTab.setStyle("-fx-text-color: white ;-fx-background-color: transparent; -fx-background: none; -fx-background-image: url('birch-plank.png'); -fx-background-repeat: repeat;");
                    tabPane.getTabs().add(playerTab);
                }
            }
        }


        /**
         * Updates the position of the tokens of each player on the scoreboard.
         * Each position is saved in a matrix, then a random translation is applied to show every token and add variety.
         *
         * @param nickname The nickname of the player whose token's position is being updated.
         * @throws RemoteException If a remote communication error occurs during token position update.
         */
        private void updateTokenPosition(String nickname) throws RemoteException {
            double[][] coords = {{0.265, 0.925}, {0.5, 0.925}, {0.72, 0.925},
                    {0.835, 0.825}, {0.62, 0.825}, {0.38, 0.825}, {0.15, 0.825},
                    {0.15, 0.725}, {0.38, 0.725}, {0.62, 0.725}, {0.835, 0.725},
                    {0.835, 0.6}, {0.62, 0.6}, {0.38, 0.6}, {0.15, 0.6},
                    {0.15, 0.5}, {0.38, 0.5}, {0.62, 0.5}, {0.835, 0.5},
                    {0.835, 0.39}, {0.5, 0.34}, {0.15, 0.39}, {0.15, 0.28}, {0.15, 0.175},
                    {0.28, 0.09}, {0.5, 0.07}, {0.72, 0.09},
                    {0.835, 0.175}, {0.835, 0.28}, {0.5, 0.2}};

            Random random = new Random();
            double lowerBound = -0.008;
            double upperBound = +0.008;


            ArrayList<Player> players = server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)).getPlayers();


            tokenRed.translateXProperty().unbind();
            tokenRed.translateYProperty().unbind();
            tokenBlue.translateXProperty().unbind();
            tokenBlue.translateYProperty().unbind();
            tokenGreen.translateXProperty().unbind();
            tokenGreen.translateYProperty().unbind();
            tokenYellow.translateXProperty().unbind();
            tokenYellow.translateYProperty().unbind();
            for (Player p : players) {
                double deltaX = lowerBound + (upperBound - lowerBound) * random.nextDouble();
                double deltaY = lowerBound + (upperBound - lowerBound) * random.nextDouble();
                int score = p.getScore();
                switch (p.getColor()) {
                    case RED:
                        tokenRed.translateXProperty().bind(scoreBoardPane.widthProperty().multiply((coords[score][0] + deltaX)));
                        tokenRed.translateYProperty().bind(scoreBoardPane.heightProperty().multiply((coords[score][1] + deltaY)));
                        break;
                    case BLUE:
                        tokenBlue.translateXProperty().bind(scoreBoardPane.widthProperty().multiply((coords[score][0] + deltaX)));
                        tokenBlue.translateYProperty().bind(scoreBoardPane.heightProperty().multiply((coords[score][1] + (deltaY))));
                        break;
                    case YELLOW:
                        tokenYellow.translateXProperty().bind(scoreBoardPane.widthProperty().multiply((coords[score][0] + deltaX)));
                        tokenYellow.translateYProperty().bind(scoreBoardPane.heightProperty().multiply((coords[score][1] + deltaY)));
                        break;
                    case GREEN:
                        tokenGreen.translateXProperty().bind(scoreBoardPane.widthProperty().multiply((coords[score][0] + deltaX)));
                        tokenGreen.translateYProperty().bind(scoreBoardPane.heightProperty().multiply((coords[score][1] + deltaY)));
                        break;
                }
            }
        }

        /**
         * Draws the grid of cards in a GridPane based on the player's nickname.
         * When the grid updates a new grid is shown.
         *
         * @param grid The GridPane where cards are displayed.
         * @param nickname The nickname of the player whose grid of cards is being drawn.
         * @throws RemoteException If a remote communication error occurs during grid drawing.
         */
        private void drawOthersGrid(GridPane grid, String nickname) throws RemoteException {
            grid.getChildren().clear();
            scrollGrid.setVvalue(1);
            PlayableGrid playableGrid = server.getGameManager().findPlayerByNickname(nickname).getPlayerArea().getGridOfCards();
            int maxX = 0, maxY = 0, minX = playableGrid.getWidth(), minY = playableGrid.getHeight();

            for (int i = 0; i < playableGrid.getWidth(); i++) {
                for (int j = 0; j < playableGrid.getHeight(); j++) {
                    if (playableGrid.getGrid()[i][j] != null && j > maxX) maxX = j;
                }
            }
            for (int j = 0; j < playableGrid.getHeight(); j++) {
                for (int i = 0; i < playableGrid.getWidth(); i++) {
                    if (playableGrid.getGrid()[i][j] != null && i > maxY) maxY = i;
                }
            }
            for (int i = playableGrid.getWidth() - 1; i >= 0; i--) {
                for (int j = playableGrid.getHeight() - 1; j >= 0; j--) {
                    if (playableGrid.getGrid()[i][j] != null && j < minX) minX = j;
                }
            }
            for (int j = playableGrid.getHeight() - 1; j >= 0; j--) {
                for (int i = playableGrid.getWidth() - 1; i >= 0; i--) {
                    if (playableGrid.getGrid()[i][j] != null && i < minY) minY = i;
                }
            }

            if (maxX < minX) {
                minX = maxX = (playableGrid.getWidth() / 2) - 1;
                minY = maxY = (playableGrid.getHeight() / 2) - 1;
            }


            for (int i = maxX + 1; i >= minX - 1; i--) {
                for (int j = maxY + 1; j >= minY - 1; j--) {
                    Pane pane = new Pane();
                    pane.setPrefSize(paneX, paneY);
                    pane.setMinSize(paneX, paneY);
                    pane.setStyle("-fx-background-color: transparent;");
                    pane.setViewOrder(100);

                    int finalI = i - 49;
                    int finalJ = (j - 49) * -1;

                    if (playableGrid.getCardByCoords(finalI, finalJ) != null) {
                        pane.getChildren().clear();
                        addCardToPane(pane, playableGrid.getCardByCoords(finalI, finalJ));
                    }
                    grid.add(pane, i, j);
                }
            }
        }

        /**
         * Draws the grid of cards on the provided GridPane based on the player's playable area.
         * Each cell in the grid corresponds to a card from the playable grid.
         * Allows dragging and dropping cards onto the grid for placement.
         *
         * @param grid       The GridPane where the cards are to be drawn.
         * @param playerHand The HBox representing the player's hand of cards.
         * @param nickname   The nickname of the player whose grid is being drawn.
         * @param stage      The main stage of the application for system pop-ups.
         * @throws RemoteException If a remote communication error occurs.
         */
        private void drawGridPane(GridPane grid, HBox playerHand, String nickname, Stage stage) throws RemoteException {
            grid.getChildren().clear();
            scrollGrid.setVvalue(1);
            PlayableGrid playableGrid = server.getGameManager().findPlayerByNickname(nickname).getPlayerArea().getGridOfCards();
            int maxX = 0, maxY = 0, minX = playableGrid.getWidth(), minY = playableGrid.getHeight();

            for (int i = 0; i < playableGrid.getWidth(); i++) {
                for (int j = 0; j < playableGrid.getHeight(); j++) {
                    if (playableGrid.getGrid()[i][j] != null && j > maxX) maxX = j;
                }
            }
            for (int j = 0; j < playableGrid.getHeight(); j++) {
                for (int i = 0; i < playableGrid.getWidth(); i++) {
                    if (playableGrid.getGrid()[i][j] != null && i > maxY) maxY = i;
                }
            }
            for (int i = playableGrid.getWidth() - 1; i >= 0; i--) {
                for (int j = playableGrid.getHeight() - 1; j >= 0; j--) {
                    if (playableGrid.getGrid()[i][j] != null && j < minX) minX = j;
                }
            }
            for (int j = playableGrid.getHeight() - 1; j >= 0; j--) {
                for (int i = playableGrid.getWidth() - 1; i >= 0; i--) {
                    if (playableGrid.getGrid()[i][j] != null && i < minY) minY = i;
                }
            }

            if (maxX < minX) {
                minX = maxX = (playableGrid.getWidth() / 2) - 1;
                minY = maxY = (playableGrid.getHeight() / 2) - 1;
            }

            for (int i = maxX + 1; i >= minX - 1; i--) {
                for (int j = maxY + 1; j >= minY - 1; j--) {
                    Pane pane = new Pane();
                    pane.setPrefSize(paneX, paneY);
                    pane.setMinSize(paneX, paneY);
                    pane.setStyle("-fx-background-color: rgba(255, 255, 255, 0.5);"); // Sets background color to grey with 50% opacity
                    pane.setViewOrder(100);

                    int finalI = i - 49;
                    int finalJ = (j - 49) * -1;

                    if (playableGrid.getCardByCoords(finalI, finalJ) != null) {
                        pane.getChildren().clear();
                        addCardToPane(pane, playableGrid.getCardByCoords(finalI, finalJ));
                    }

                    pane.setOnDragOver(event -> {
                        if (event.getGestureSource() != pane && event.getDragboard().hasString()) {
                            event.acceptTransferModes(TransferMode.MOVE);
                        }
                        event.consume();
                    });


                    pane.setOnDragDropped(event -> {
                        Dragboard db = event.getDragboard();
                        boolean success = false;
                        if (db.hasString()) {
                            if ((finalI % 2 != 0 && finalJ % 2 != 0) || (finalI % 2 == 0 && finalJ % 2 == 0)) {
                                PlayableCard droppedCard = new Gson().fromJson(db.getString(), PlayableCard.class);
                                int cardId = droppedCard.getPlayingCard().getId();
                                if (droppedCard.getPlayingCard().getId() > 80 && droppedCard.getPlayingCard().getId() < 87) {
                                    if ((finalI == 0) && (finalJ == 0)) {
                                        try {
                                            gameController.placeStarterCard(0, nickname, droppedCard.getPlayingCard().isSide());
                                            gameController.drawStartingHand(nickname);
                                            drawHand(playerHand, nickname);
                                            drawGridPane(grid, playerHand, nickname, stage);
                                            success = true;
                                        } catch (RemoteException | PlayerUndefinedException | NotPlaceableException |
                                                 DeckIsFinishedException | InterruptedException e) {
                                            throw new RuntimeException(e);
                                        }
                                    } else {
                                        systemPopup(stage, "Place the starter card in the middle.");
                                    }
                                } else {
                                    try {
                                        if (!client.isTurnFlag()) {
                                            systemPopup(stage, "It is not your turn.");

                                        } else if (!client.isPlaceFlag()) {
                                            systemPopup(stage, "You already placed a card this turn.");

                                        } else if (client.isDrawFlag()) {
                                            systemPopup(stage, "You are a card short, draw one");
                                        } else {
                                            gameController.placeCard(selectedCard, nickname, droppedCard.getPlayingCard().isSide(), finalI, finalJ);
                                            drawGridPane(grid, playerHand, nickname, stage);
                                            updateTokenPosition(nickname);
                                            success = true;
                                        }
                                    } catch (NotPlaceableException e) {
                                        systemPopup(stage, "Invalid placement.");
                                    } catch (GoldCostException e) {
                                        systemPopup(stage, "Not enough resources to place gold card.");
                                    } catch (RemoteException | PlayerUndefinedException | InterruptedException e) {
                                        throw new RuntimeException(e);
                                    }

                                    try {
                                        client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)));
                                    } catch (RemoteException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            } else {
                                systemPopup(stage, "Not a valid position.");
                            }

                            event.setDropCompleted(success);
                            event.consume();
                        }

                    });
                    grid.add(pane, i, j);
                }
            }
        }

        /**
         * Creates and returns a VBox containing a chat area, input field, and send button.
         * Configures the chat UI elements such as styling, size, and interaction behavior.
         * Initializes chat with existing messages and starts watching for new messages.
         *
         * @param chatArea The TextArea where chat messages are displayed.
         * @param nickname The nickname of the player using the chat.
         * @return A VBox containing the chat UI elements.
         */
        public VBox createChat(TextArea chatArea, String nickname) {
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();


            chatArea.setEditable(false);

            TextField inputField = new TextField();
            inputField.setPromptText("Type a message...");
            inputField.setPrefWidth((screenBounds.getWidth() / 4));

            Button sendButton = new Button("Send");
            sendButton.setOnAction(e -> {
                try {
                    sendMessage(inputField, chatArea, nickname);
                } catch (RemoteException ex) {
                    throw new RuntimeException(ex);
                }
            });
            startFileWatcher(CHAT_FILE, chatArea, nickname);
            loadMessages(CHAT_FILE, chatArea, nickname);



            // Set border styles for the input field and send button
            // Set background color, border styles, and rounded corners for the input field and send button
            inputField.setStyle(" -fx-border-color: gray; -fx-border-width: 1px; -fx-background-radius: 5px; -fx-border-radius: 5px;");
            sendButton.setStyle("-fx-border-color: gray; -fx-border-width: 1px; -fx-background-radius: 5px; -fx-border-radius: 5px;");


            HBox textSend = new HBox(inputField, sendButton);
            textSend.setSpacing(10);
            textSend.setAlignment(Pos.CENTER); // Center the content horizontally
            textSend.setMaxWidth(Double.MAX_VALUE); // Set HBox to expand to its parent's width

            VBox chatBox = new VBox(5, chatArea, textSend);
            chatBox.setStyle("-fx-background-color: white; -fx-background-radius: 15;"); // Set rounded corners for chat box
            chatBox.setPadding(new Insets(10)); // Add padding for better appearance

            // Set minimum width for chat box
            chatBox.setMinWidth(screenBounds.getWidth() / 4);

            return chatBox;
        }

        /**
         * Adds a graphical representation of a dropped card to the specified Pane.
         * The card is displayed centered within the Pane and its position adjusts
         * dynamically with changes in the Pane's size.
         *
         * @param pane         The Pane where the card will be added.
         * @param droppedCard  The PlayableCard object representing the dropped card.
         */
        public void addCardToPane(Pane pane, PlayableCard droppedCard) {
            int cardId = droppedCard.getPlayingCard().getId();
            int[] numCardPlaced = new int[]{droppedCard.getOrderOfPlacing()};


            String cardImagePath = "";
            if (!droppedCard.getPlayingCard().isSide()) {
                if (cardId < 10) {
                    cardImagePath = "/Cards/Fronts/00" + cardId + ".png";
                } else if (cardId < 100) {
                    cardImagePath = "/Cards/Fronts/0" + cardId + ".png";
                } else {
                    cardImagePath = "/Cards/Fronts/" + cardId + ".png";
                }
            } else {

                if (cardId < 11) {
                    cardImagePath = "/Cards/Backs/001.png";
                } else if (cardId < 21) {
                    cardImagePath = "/Cards/Backs/011.png";
                } else if (cardId < 31) {
                    cardImagePath = "/Cards/Backs/021.png";
                } else if (cardId < 41) {
                    cardImagePath = "/Cards/Backs/031.png";
                } else if (cardId < 51) {
                    cardImagePath = "/Cards/Backs/041.png";
                } else if (cardId < 61) {
                    cardImagePath = "/Cards/Backs/051.png";
                } else if (cardId < 71) {
                    cardImagePath = "/Cards/Backs/061.png";
                } else if (cardId < 81) {
                    cardImagePath = "/Cards/Backs/071.png";
                } else if (cardId < 87) {
                    cardImagePath = "/Cards/Backs/0" + cardId + ".png";
                } else if (cardId < 102) {
                    cardImagePath = "/Cards/Backs/087.png";
                } else {
                    cardImagePath = "/Cards/Backs/" + cardId + ".png";
                }
            }


            URL imageUrl = getClass().getResource(cardImagePath);
            if (imageUrl == null) {
                System.err.println("Impossibile trovare l'immagine: " + cardImagePath);
            } else {
                // Carica l'immagine dall'URL
                Image image = new Image(imageUrl.toExternalForm());

                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(cardX);
                imageView.setFitHeight(cardY);
                imageView.setPreserveRatio(true);

                // Aggiungi l'ImageView a dove serve nel tuo layout
                // Ad esempio, aggiungi a un'istanza di Pane o ad un altro layout JavaFX
                pane.getChildren().add(imageView);

                // Use listeners to center the imageView when the pane's size changes
                pane.widthProperty().addListener((obs, oldVal, newVal) -> {
                    imageView.setTranslateX((pane.getWidth() - imageView.getFitWidth()) / 2);
                });

                pane.heightProperty().addListener((obs, oldVal, newVal) -> {
                    imageView.setTranslateY((pane.getHeight() - imageView.getFitHeight()) / 2);
                });

                // Initial positioning
                imageView.setTranslateX((pane.getWidth() - imageView.getFitWidth()) / 2);
                imageView.setTranslateY((pane.getHeight() - imageView.getFitHeight()) / 2);

                pane.setViewOrder(-numCardPlaced[0]);
            }


        }

        /**
         * Creates a StackPane containing the top card image of the specified deck type
         * (gold or resource) for the given player. This method handles mouse hover,
         * click events, and specific card drawing logic based on the deckType.
         *
         * @param deckType      Type of deck ("gold" or "resource").
         * @param nickname      Player's nickname.
         * @param gold          HBox container for gold cards.
         * @param resource      HBox container for resource cards.
         * @param playerHand    HBox container for player's hand.
         * @param resourceLine  HBox container for the two common resource cards.
         * @param goldLine      HBox container for the two common gold cards.
         * @param stage         JavaFX Stage for UI operations.
         * @return StackPane    StackPane containing the top card image of the specified deck.
         * @throws RemoteException If a remote communication error occurs.
         */
        public StackPane getDeckTop(String deckType, String nickname, HBox gold, HBox resource, HBox playerHand, HBox resourceLine, HBox goldLine, Stage stage) throws RemoteException {
            ImageView imageView;

            Image image = null;
            switch (deckType) {
                case "gold":
                    Deck<GoldCard> goldDeck = server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)).getCommonArea().getGoldDeck();
                    GoldCard topGold = goldDeck.getCards().get(goldDeck.getIndexOfTheHeadCard());
                    switch (topGold.getKingdom()) {
                        case MUSHROOM -> image = new Image(getClass().getResourceAsStream("/Cards/Backs/041.png"));
                        case PLANT -> image = new Image(getClass().getResourceAsStream("/Cards/Backs/051.png"));
                        case ANIMAL -> image = new Image(getClass().getResourceAsStream("/Cards/Backs/061.png"));
                        case INSECT -> image = new Image(getClass().getResourceAsStream("/Cards/Backs/071.png"));
                    }
                    imageView = new ImageView();
                    break;
                case "resource":
                    Deck<ResourceCard> resourceDeck = server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)).getCommonArea().getResourceDeck();
                    ResourceCard topRes = resourceDeck.getCards().get(resourceDeck.getIndexOfTheHeadCard());
                    switch (topRes.getKingdom()) {
                        case MUSHROOM -> image = new Image(getClass().getResourceAsStream("/Cards/Backs/001.png"));
                        case PLANT -> image = new Image(getClass().getResourceAsStream("/Cards/Backs/011.png"));
                        case ANIMAL -> image = new Image(getClass().getResourceAsStream("/Cards/Backs/021.png"));
                        case INSECT -> image = new Image(getClass().getResourceAsStream("/Cards/Backs/031.png"));
                    }
                    break;
            }
            imageView = new ImageView(image);
            imageView.setFitWidth(cardX);
            imageView.setFitHeight(cardY);
            final ImageView[] finalImageView = {imageView};
            finalImageView[0].setOnMouseEntered(mouseEvent -> {
                finalImageView[0].setCursor(Cursor.HAND);

            });

            Rectangle rightBorder = new Rectangle(10, cardY, Color.DARKGREEN);
            Rectangle bottomBorder = new Rectangle(cardX + 10, 10, Color.DARKGREEN);

            // StackPane to hold the image and the borders
            StackPane stackPane = new StackPane();
            stackPane.getChildren().addAll(rightBorder, bottomBorder, imageView);

            // Adjust border positions
            StackPane.setMargin(rightBorder, new Insets(0, 0, 0, cardX - 15));
            StackPane.setMargin(bottomBorder, new Insets(cardY - 3, 0, 0, 0));

            // Adjust alignment of borders
            StackPane.setAlignment(rightBorder, Pos.BOTTOM_RIGHT); // Adjust alignment as needed
            StackPane.setAlignment(bottomBorder, Pos.BOTTOM_RIGHT); // Adjust alignment as needed

            DropShadow borderGlow = new DropShadow();
            borderGlow.setColor(Color.YELLOW);
            borderGlow.setWidth(20);
            borderGlow.setHeight(20);

            // Change opacity and add border on mouse hover
            finalImageView[0].setOnMouseEntered(event -> {
                finalImageView[0].setCursor(Cursor.HAND);
                finalImageView[0].setOpacity(0.8); // Set desired hover opacity
                finalImageView[0].setEffect(borderGlow); // Apply white border
            });

            finalImageView[0].setOnMouseExited(event -> {
                finalImageView[0].setOpacity(1.0); // Reset opacity
                finalImageView[0].setEffect(null); // Remove border
            });
            finalImageView[0].setOnMouseClicked(mouseEvent -> {
                try {
                    if (!client.isTurnFlag()) systemPopup(stage, "It is not your turn.");
                    else if (!client.isDrawFlag()) systemPopup(stage, "Place a card before drawing");
                    else {
                        if (deckType == "resource") {
                            gameController.drawDeckCard("resource", nickname);
                            StackPane newDeckTop = getDeckTop("resource", nickname, gold, resource, playerHand, resourceLine, goldLine, stage);
                            playerHand.getChildren().clear();
                            drawHand(playerHand, nickname);
                            resource.getChildren().clear();
                            resource.getChildren().addAll(newDeckTop, resourceLine);
                        } else {
                            gameController.drawDeckCard("gold", nickname);
                            StackPane newDeckTop = getDeckTop("gold", nickname, gold, resource, playerHand, resourceLine, goldLine, stage);
                            playerHand.getChildren().clear();
                            drawHand(playerHand, nickname);
                            gold.getChildren().clear();
                            gold.getChildren().addAll(newDeckTop, goldLine);
                        }
                    }
                } catch (RemoteException | PlayerUndefinedException | InterruptedException |
                         DeckIsFinishedException e) {
                    throw new RuntimeException(e);
                }
            });

            return stackPane;

            //return finalImageView[0];
        }

        /**
         * Draws and manages the display of common cards (gold and resource) in their respective
         * HBox containers. This method sets up event handlers for mouse interactions such as drawing
         * cards when clicked.
         *
         * @param gold           HBox container for gold cards.
         * @param resource       HBox container for resource cards.
         * @param topGold        AtomicReference to hold the StackPane of the top gold card.
         * @param topResource    AtomicReference to hold the StackPane of the top resource card.
         * @param resourceLine  HBox container for the two common resource cards.
         * @param goldLine      HBox container for the two common gold cards.
         * @param nickname       Player's nickname.
         * @param playerHand     HBox container for player's hand.
         * @param stage          JavaFX Stage for UI operations.
         * @throws RemoteException If a remote communication error occurs.
         */
        public void drawCommonCards(HBox gold, HBox resource, AtomicReference<StackPane> topGold, AtomicReference<StackPane> topResource, HBox resourceLine, HBox goldLine, String nickname, HBox playerHand, Stage stage) throws RemoteException {
            ArrayList<GoldCard> commonGolds = server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)).getCommonArea().getCommonGoldCardsAsList();
            ArrayList<ResourceCard> commonResources = server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)).getCommonArea().getCommonResourceCardsAsList();
            goldLine.getChildren().clear();
            resourceLine.getChildren().clear();
            topGold.set(getDeckTop("gold", nickname, gold, resource, playerHand, resourceLine, goldLine, stage));
            topResource.set(getDeckTop("resource", nickname, gold, resource, playerHand, resourceLine, goldLine, stage));

            for (GoldCard goldCard : commonGolds) {
                int cardId = goldCard.getId();
                String cardImagePath;
                if (cardId < 10) {
                    cardImagePath = "/Cards/Fronts/00" + cardId + ".png";
                } else if (cardId < 100) {
                    cardImagePath = "/Cards/Fronts/0" + cardId + ".png";
                } else {
                    cardImagePath = "/Cards/Fronts/" + cardId + ".png";
                }
                Image cardImage = new Image(getClass().getResourceAsStream(cardImagePath), cardX, cardY, false, false);
                PlayableCard playableCard = new PlayableCard(goldCard);
                CardView card = new CardView(playableCard, new ImageView(cardImage));
                card.getImageView().setFitWidth(cardX);
                card.getImageView().setFitHeight(cardY);
                goldLine.getChildren().add(card);

                card.setOnMouseEntered(mouseEvent -> {
                    card.setCursor(Cursor.HAND);
                });

                card.setOnMouseClicked(mouseEvent -> {
                    try {
                        if (!client.isTurnFlag()) systemPopup(stage, "It is not your turn.");
                        else if (!client.isDrawFlag()) systemPopup(stage, "Place a card before drawing");
                        else {
                            gameController.drawCommonCard("gold", commonGolds.indexOf(goldCard), nickname);
                            goldLine.getChildren().clear();
                            topGold.set(getDeckTop("gold", nickname, gold, resource, playerHand, resourceLine, goldLine, stage));
                            goldLine.getChildren().clear();
                            gold.getChildren().clear();
                            gold.getChildren().addAll(topGold.get(), goldLine);
                            drawHand(playerHand, nickname);
                            drawCommonCards(gold, resource, topGold, topResource, resourceLine, goldLine, nickname, playerHand, stage);
                        }
                    } catch (RemoteException | PlayerUndefinedException | InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
            gold.getChildren().clear();
            gold.getChildren().addAll(topGold.get(), goldLine);

            for (ResourceCard resourceCard : commonResources) {
                int cardId = resourceCard.getId();
                String cardImagePath;
                if (cardId < 10) {
                    cardImagePath = "/Cards/Fronts/00" + cardId + ".png";
                } else if (cardId < 100) {
                    cardImagePath = "/Cards/Fronts/0" + cardId + ".png";
                } else {
                    cardImagePath = "/Cards/Fronts/" + cardId + ".png";
                }
                Image cardImage = new Image(getClass().getResourceAsStream(cardImagePath), cardX, cardY, false, false);
                PlayableCard playableCard = new PlayableCard(resourceCard);
                CardView card = new CardView(playableCard, new ImageView(cardImage));
                card.getImageView().setFitWidth(cardX);
                card.getImageView().setFitHeight(cardY);
                resourceLine.getChildren().add(card);

                card.setOnMouseEntered(mouseEvent -> {
                    card.setCursor(Cursor.HAND);
                });

                card.setOnMouseClicked(mouseEvent -> {
                    try {
                        if (!client.isTurnFlag()) systemPopup(stage, "It is not your turn.");
                        else if (!client.isDrawFlag()) systemPopup(stage, "Place a card before drawing.");
                        else {
                            gameController.drawCommonCard("Resource", commonResources.indexOf(resourceCard), nickname);
                            topResource.set(getDeckTop("resource", nickname, gold, resource, playerHand, resourceLine, goldLine, stage));
                            resourceLine.getChildren().clear();
                            resource.getChildren().clear();
                            resource.getChildren().addAll(topResource.get(), resourceLine);
                            drawHand(playerHand, nickname);
                            drawCommonCards(gold, resource, topGold, topResource, resourceLine, goldLine, nickname, playerHand, stage);
                        }
                    } catch (RemoteException | PlayerUndefinedException | InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
            resource.getChildren().clear();
            resource.getChildren().addAll(topResource.get(), resourceLine);
        }

        /**
         * Draws and manages the display of objective cards in the specified HBox container.
         * This method sets up event handlers for mouse interactions such as choosing objective
         * cards when clicked.
         *
         * @param objectiveHand  HBox container for objective cards.
         * @param playerHand     HBox container for player's hand.
         * @param nickname       Player's nickname.
         * @throws RemoteException If a remote communication error occurs.
         */
        public void drawObjectiveHand(HBox objectiveHand, HBox playerHand, String nickname) throws RemoteException {
            ArrayList<ObjectiveCard> hand = server.getGameManager().findPlayerByNickname(nickname).getObjectiveCards();
            for (ObjectiveCard oc : hand) {
                int cardId = oc.getId();
                String cardImagePath = "";
                if (cardId < 10) {
                    cardImagePath = "/Cards/Fronts/00" + cardId + ".png";
                } else if (cardId < 100) {
                    cardImagePath = "/Cards/Fronts/0" + cardId + ".png";
                } else {
                    cardImagePath = "/Cards/Fronts/" + cardId + ".png";
                }
                Image cardImage = new Image(getClass().getResourceAsStream(cardImagePath), cardX, cardY, false, false);
                ImageView card = new ImageView(cardImage);
                objectiveHand.getChildren().add(card);

                if (hand.size() > 1) {
                    card.setOnMouseEntered(mouseEvent -> {
                        card.setCursor(Cursor.HAND);
                    });
                }

                card.setOnMouseClicked(mouseEvent -> {
                    if (hand.size() > 1) {
                        try {
                            gameController.chooseObjective(hand.indexOf(oc), nickname);
                            objectiveHand.getChildren().clear();
                            drawHand(playerHand, nickname);
                            drawObjectiveHand(objectiveHand, playerHand, nickname);
                        } catch (RemoteException | PlayerUndefinedException e) {
                            throw new RuntimeException(e);
                        }
                    } else {
                        card.setCursor(Cursor.DEFAULT);
                    }
                });

            }
        }

        /**
         * Draws and manages the display of player's hand cards in the specified HBox container.
         * This method sets up event handlers for mouse interactions such as flipping and dragging cards.
         *
         * @param playerHand  HBox container for player's hand.
         * @param nickname    Player's nickname.
         * @throws RemoteException If a remote communication error occurs.
         */
        public void drawHand(HBox playerHand, String nickname) throws RemoteException {
            playerHand.getChildren().clear();
            ArrayList<Object> hand = server.getGameManager().findPlayerByNickname(nickname).getObjectHand().getCardsAsList();
            for (Object rc : hand) {
                // replace with your image file path
                int cardId = ((PlayableCard) rc).getPlayingCard().getId();
                String cardImagePath = "";
                if (!((PlayableCard) rc).getPlayingCard().isSide()) {
                    if (cardId < 10) {
                        cardImagePath = "/Cards/Fronts/00" + cardId + ".png";
                    } else if (cardId < 100) {
                        cardImagePath = "/Cards/Fronts/0" + cardId + ".png";
                    } else {
                        cardImagePath = "file:main/resources/Cards/Fronts/" + cardId + ".png";
                    }
                } else {
                    if (cardId < 11) {
                        cardImagePath = "/Cards/Backs/001.png";
                    } else if (cardId < 21) {
                        cardImagePath = "/Cards/Backs/011.png";
                    } else if (cardId < 31) {
                        cardImagePath = "/Cards/Backs/021.png";
                    } else if (cardId < 41) {
                        cardImagePath = "/Cards/Backs/031.png";
                    } else if (cardId < 51) {
                        cardImagePath = "/Cards/Backs/041.png";
                    } else if (cardId < 61) {
                        cardImagePath = "/Cards/Backs/051.png";
                    } else if (cardId < 71) {
                        cardImagePath = "/Cards/Backs/061.png";
                    } else if (cardId < 81) {
                        cardImagePath = "/Cards/Backs/071.png";
                    } else if (cardId < 87) {
                        cardImagePath = "/Cards/Backs/0" + cardId + ".png";
                    } else if (cardId < 102) {
                        cardImagePath = "/Cards/Backs/087.png";
                    } else {
                        cardImagePath = "/Cards/Backs/" + cardId + ".png";
                    }
                }
                Image cardImage = new Image(getClass().getResourceAsStream(cardImagePath), cardX, cardY, false, false);
                CardView card = new CardView((PlayableCard) rc, new ImageView(cardImage));
                card.getImageView().setFitWidth(cardX);
                card.getImageView().setFitHeight(cardY);
                playerHand.getChildren().add(card);

                card.setOnMouseEntered(mouseEvent -> {
                    card.setCursor(Cursor.HAND);
                });


                card.setOnMouseClicked(mouseEvent -> {
                    try {
                        gameController.flipCard(nickname, card.getAssociatedObject().getPlayingCard().getId());
                        drawHand(playerHand, nickname);
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    } catch (PlayerUndefinedException e) {
                        throw new RuntimeException(e);
                    }
                });

                card.setOnDragDetected(event -> {
                    String serializedCard = new Gson().toJson((PlayableCard) rc);
                    selectedCard = hand.indexOf(rc);
                    Dragboard db = card.startDragAndDrop(TransferMode.ANY);
                    ClipboardContent content = new ClipboardContent();
                    content.putString(serializedCard);
                    db.setContent(content);
                    db.setDragView(card.getImageView().getImage());
                    event.consume();
                });

                card.setOnDragDone(event -> {
                    if (event.getTransferMode() == TransferMode.MOVE) {
                        playerHand.getChildren().remove(card);
                    }
                    event.consume();
                });


            }
        }

        /**
         * This class represents each card as its data and a corresponding image.*/
        public class CardView extends StackPane {
            private PlayableCard playableCard;
            private ImageView imageView;

            public CardView(PlayableCard playableCard, ImageView imageView) {
                this.playableCard = playableCard;
                this.imageView = imageView;
                getChildren().add(imageView);
            }
            /** Getters */
            public PlayableCard getAssociatedObject() {
                return playableCard;
            }

            public ImageView getImageView() {
                return imageView;
            }
        }

        /**
         * Sends a chat message from the input field to the game chat and updates the chat area
         * immediately after sending the message.
         *
         * @param inputField  TextField containing the chat message.
         * @param chatArea    TextArea where chat messages are displayed.
         * @param nickname    Player's nickname.
         * @throws RemoteException If a remote communication error occurs.
         */
        private void sendMessage(TextField inputField, TextArea chatArea, String nickname) throws RemoteException {
            String message = inputField.getText().trim();
            if (!message.isEmpty()) {
                    gameController.messageToChat(message, nickname);
                    loadMessages(CHAT_FILE, chatArea, nickname); // Update chat area immediately after sending a message

            }
        }

        /**
         * Loads chat messages from a file into the specified TextArea for the player's chat area.
         * This method scrolls the chat area to the bottom after loading messages.
         *
         * @param filePath   Path to the file containing chat messages.
         * @param chatArea   TextArea where chat messages are displayed.
         * @param nickname   Player's nickname.
         */
        private void loadMessages(String filePath, TextArea chatArea, String nickname) {
            try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
                List<String> lines = reader.lines().collect(Collectors.toList());
                Platform.runLater(() -> {
                    chatArea.clear();
                    lines.forEach(line -> chatArea.appendText(line + "\n"));
                    chatArea.setScrollTop(Double.MAX_VALUE); // Scroll to the bottom
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        /**
         * Starts a file watcher that monitors changes to the specified file and updates the chat area
         * immediately after a modification is detected.
         *
         * @param filePath   Path to the file to monitor for changes.
         * @param chatArea   TextArea where chat messages are displayed.
         * @param nickname   Player's nickname.
         */
        private void startFileWatcher(String filePath, TextArea chatArea, String nickname) {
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

                                    loadMessages(filePath, chatArea, nickname);
                                }
                            }
                            key.reset();
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                });
                fileWatcherThread.setDaemon(true);
                fileWatcherThread.start();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * The login window.
     */
    private class LoginWindow extends Stage {


        /**
         * Constructs a new LoginWindow instance.
         *
         * @param primaryStage The primary Stage of the application.
         */
        public LoginWindow(Stage primaryStage) {


            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getBounds();
            double screenWidth = bounds.getWidth();
            double screenHeight = bounds.getHeight();


            Image backgroundImage = new Image(getClass().getResourceAsStream("/loginBackground.jpg"));


            // Create a background image
            BackgroundSize backgroundSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true);
            BackgroundImage backgroundImg = new BackgroundImage(backgroundImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize);
            Background background = new Background(backgroundImg);
            Background transparentBackground = new Background(new BackgroundFill(Color.TRANSPARENT, CornerRadii.EMPTY, Insets.EMPTY));


            // Create a background with the image


            // Create the image view
            Image image = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/codexlogo1.png")));

            ImageView imageView = new ImageView(image);

            // Bind image dimensions to stage dimensions for resizing
            imageView.setFitWidth(screenWidth / 1.5);
            imageView.setFitHeight(screenHeight / 1.5);
            imageView.setPreserveRatio(true);

            // Create a label and text field for nickname
            Label nameLabel = new Label("Nickname:");
            TextField nameTextField = new TextField();

            // Create a login button
            Button loginButton = new Button("Login");

            // Set up action handling for the login button
            loginButton.setOnAction(event -> {
                // Handle login action here
                String nickname = nameTextField.getText();
                try {
                    loginButton.setDisable(true);
                    server.setNickname(nickname, client);
                    System.out.println("Logged in with nickname: " + nickname);
                    Stage lobbyStage = new Stage();
                    lobbyStage.setTitle("Lobby");
                    Lobby lobby = new Lobby(lobbyStage, nickname);
                    close();
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } catch (NicknameAlreadyTakenException e) {
                    systemPopup(primaryStage, e.getMessage());
                    loginButton.setDisable(false);
                } catch (CrashedPlayerReturnException e) {
                    try {
                        systemPopup(primaryStage, e.getMessage());
                        Player.GameState gamestate = server.getGameManager().findPlayerByNickname(nickname).getGameState();
                        switch (gamestate) {
                            case Player.GameState.LOBBY, Player.GameState.ENDED:
                                Stage lobbyStage = new Stage();
                                lobbyStage.setTitle("Lobby");
                                Lobby lobby = new Lobby(lobbyStage, nickname);
                                primaryStage.close();
                            case Player.GameState.STARTERCARD, Player.GameState.OBJECTIVE, Player.GameState.MAINGAME,
                                 Player.GameState.MIDTURN:
                                Stage mainGameStage = new Stage();
                                mainGameStage.setFullScreen(true);
                                mainGameStage.setTitle("Codex Naturalis");
                                MainGame mainGame = new MainGame(mainGameStage, nickname);
                                primaryStage.close();

                        }
                    } catch (RemoteException ex) {
                        throw new RuntimeException(ex);
                    } catch (InterruptedException ex) {
                        throw new RuntimeException(ex);
                    } catch (PlayerUndefinedException ex) {
                        throw new RuntimeException(ex);
                    } catch (DeckIsFinishedException ex) {
                        throw new RuntimeException(ex);
                    } catch (NotPlaceableException ex) {
                        throw new RuntimeException(ex);
                    }

                }
                // You can add further logic for login process
            });

            // Layout for login window

            VBox loginLayout = new VBox(10);
            HBox textAndButton = new HBox();
            textAndButton.setSpacing(8);

            loginLayout.getChildren().addAll(imageView, textAndButton);
            loginLayout.setAlignment(Pos.TOP_CENTER);
            nameTextField.setPrefWidth(500);
            textAndButton.getChildren().addAll(nameTextField, loginButton);


            loginLayout.setPadding(new Insets(50));
            loginLayout.setAlignment(Pos.TOP_CENTER);
            loginLayout.setBackground(transparentBackground);
            textAndButton.setAlignment(Pos.CENTER);

            // Main layout for the scene
            BorderPane root = new BorderPane();
            root.setTop(loginLayout);
            BorderPane.setAlignment(imageView, Pos.CENTER);

            // Create a StackPane to hold the login layout and make it scalable
            StackPane centerPane = new StackPane();
            centerPane.setBackground(background);
            centerPane.getChildren().add(loginLayout);
            centerPane.setAlignment(Pos.CENTER);
            centerPane.prefWidthProperty().bind(root.widthProperty());
            centerPane.prefHeightProperty().bind(root.heightProperty());
            root.setCenter(centerPane);


            // Create the scene and set it to the stage
            Scene scene = new Scene(root);
            setScene(scene);
            setTitle("Login Window");

            // Set the stage to full screen

        }

        /**
         * Displays a system popup with a message.
         *
         * @param ownerStage The Stage to center the popup on.
         * @param message    The message to display in the popup.
         */
        public static void systemPopup(Stage ownerStage, String message) {
            Label messageLabel = new Label(message);
            messageLabel.setStyle(
                    "-fx-background-color: white; " +
                            "-fx-padding: 10px; " +
                            "-fx-border-color: black; " +
                            "-fx-border-width: 1px; " +
                            "-fx-background-radius: 10px; " +
                            "-fx-border-radius: 10px;" +
                            "-fx-font-size: 20px;"
            );

            StackPane pane = new StackPane(messageLabel);
            pane.setStyle("-fx-background-color: transparent;");

            Stage popupStage = new Stage();
            popupStage.initOwner(ownerStage);
            popupStage.initModality(Modality.NONE);
            popupStage.initStyle(javafx.stage.StageStyle.TRANSPARENT);
            popupStage.setAlwaysOnTop(true);

            Scene scene = new Scene(pane, Color.TRANSPARENT);
            popupStage.setScene(scene);

            popupStage.show();

            Platform.runLater(() -> {
                double x = ownerStage.getX() + (ownerStage.getWidth() - pane.getWidth()) / 2;
                double y = ownerStage.getY() + (ownerStage.getHeight() - pane.getHeight()) / 2;
                popupStage.setX(x);
                popupStage.setY(y);
            });

            FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), pane);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(event -> popupStage.close());

            Timeline delay = new Timeline(new KeyFrame(Duration.seconds(2), e -> fadeOut.play()));
            delay.play();
        }
    }
    /**
     * Represents a screen displaying game results with medals and player nicknames.
     */
    public class ResultsScreen extends Stage {
        private static final double ASPECT_RATIO = 9.0 / 16.0;

        /**
         * Constructs a ResultsScreen instance to display game results.
         *
         * @param stage    The primary Stage to display the results screen on.
         * @param nickname The nickname of the player whose results are displayed.
         * @throws RemoteException If there's an issue with remote communication.
         */
        public ResultsScreen(Stage stage, String nickname) throws RemoteException {
            Screen screen = Screen.getPrimary();
            // Half of the screen width for the medals
            double screenWidth = screen.getBounds().getWidth();  // Width of the scene
            double screenHeight = screen.getBounds().getHeight();  // Height of the scene
            double medalWidth = screenWidth / 5;  // Half the screen width divided by 4 medals
            double medalHeight = medalWidth / ASPECT_RATIO;  // Maintain 9:16 aspect ratio

            ArrayList<Player> playerList = server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)).getPlayers();
            Collections.sort(playerList, new PlayerComparator());
            ArrayList<String> nickPodium = new ArrayList<>();
            for (int i = 0; i < playerList.size(); i++) {
                nickPodium.add(playerList.get(i).getNickname());
            }
            for (int i = 0; i <= 4 - playerList.size(); i++) {
                nickPodium.add("");
            }

            StackPane goldMedalPane = createMedalPane("goldMedal.png", nickPodium.get(0), medalWidth, medalHeight);
            StackPane silverMedalPane = createMedalPane("silverMedal.png", nickPodium.get(1), medalWidth, medalHeight);
            StackPane bronzeMedalPane = createMedalPane("bronzeMedal.png", nickPodium.get(2), medalWidth, medalHeight);
            StackPane woodMedalPane = createMedalPane("ironMedal.png", nickPodium.get(3), medalWidth, medalHeight);

            // Creating an HBox to hold the medal StackPanes horizontally
            HBox hbox = new HBox(20);
            hbox.getChildren().addAll(
                    goldMedalPane,
                    silverMedalPane,
                    bronzeMedalPane,
                    woodMedalPane
            );
            hbox.setPadding(new Insets(20));

            // Creating a generic background
            BackgroundImage backgroundImage = new BackgroundImage(
                    new Image("spruce-plank.png", screenWidth, screenHeight, false, true),
                    BackgroundRepeat.REPEAT, BackgroundRepeat.REPEAT,
                    BackgroundPosition.DEFAULT, BackgroundSize.DEFAULT);
            Background background = new Background(backgroundImage);
            hbox.setBackground(background);
            hbox.setAlignment(Pos.CENTER);
            // Setting up the scene
            Scene scene = new Scene(hbox, screenWidth, screenHeight);

            // Setting up the stage
            stage.setTitle("Results Screen");
            stage.setScene(scene);
            stage.setFullScreen(true);
            stage.show();
        }

        /**
         * Comparator for sorting Player objects based on their scores in descending order.
         */
        private class PlayerComparator implements Comparator<Player> {
            @Override
            public int compare(Player p1, Player p2) {
                return p2.getScore().compareTo(p1.getScore());
            }
        }

        /**
         * Creates a StackPane containing a medal image and player's name label.
         *
         * @param imageName  The filename of the medal image.
         * @param playerName The nickname of the player.
         * @param width      The width of the medal pane.
         * @param height     The height of the medal pane.
         * @return StackPane containing the medal image and player's name.
         */
        private StackPane createMedalPane(String imageName, String playerName, double width, double height) {
            ImageView medalImage = new ImageView(new Image(imageName));
            medalImage.setFitWidth(width);
            medalImage.setFitHeight(height);

            Label label = new Label(playerName);
            label.setStyle("-fx-font-size: 25px; -fx-text-fill: black;");

            // Calculate the percentage of image height corresponding to 50 pixels
            double percentage = -(115 / height) * 100.0;
            // Set translateY to a percentage of the image height
            label.setTranslateY(-(percentage / 100.0) * height);

            StackPane stackPane = new StackPane();
            stackPane.getChildren().addAll(medalImage, label);

            return stackPane;
        }





    }

}





