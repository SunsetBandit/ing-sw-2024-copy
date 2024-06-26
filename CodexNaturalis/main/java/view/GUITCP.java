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
import javafx.stage.*;
import javafx.util.Duration;
import main.java.Exceptions.*;
import main.java.client.RMI.Skeleton;
import main.java.client.TCP.SkeletonTCP;
import main.java.server.model.card.GoldCard;
import main.java.server.model.card.ObjectiveCard;
import main.java.server.model.card.ResourceCard;
import main.java.server.model.game.CommonArea;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.game.managecards.Deck;
import main.java.server.model.player.Hand;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlacementCard;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.model.player.playarea.PlayableGrid;
import main.java.server.model.player.playarea.PlayerArea;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;

import java.io.*;
import java.net.Socket;
import java.nio.file.*;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

public class GUITCP extends Application {
    public GameManager gameManager;
    ObservableList<String> gameNames = FXCollections.observableArrayList();
    //static Registry registry;
    static SkeletonTCP client;
    //static GameManagerControllerInterface server;
    static GameControllerInterface gameController;
    final String CHAT_FILE = "main/resources/chat";
    TextArea chatArea = new TextArea();
    TextArea chatArea1 = new TextArea();
    ScrollPane scrollGrid = new ScrollPane();
    Circle tokenRed = new Circle(30, Color.RED);
    Circle tokenBlue = new Circle(30, Color.BLUE);
    Circle tokenGreen = new Circle(30, Color.GREEN);
    Circle tokenYellow = new Circle(30, Color.YELLOW);
    Pane scoreBoardPane = new Pane();

    private static ObjectOutputStream outputStream;
    private static ObjectInputStream inputStream;
     // identificatore univoco del giocatore


    public GUITCP() throws RemoteException, NotBoundException, IOException, ClassNotFoundException {
    }



    ArrayList<Game> games;



    @Override
    public void start(Stage primaryStage) throws NoGamesException, InterruptedException, IOException, DeckIsFinishedException, PlayerUndefinedException, NotPlaceableException {

        try
        {

            Socket socket = new Socket("127.0.0.1", 5090);
            Socket heartbeatSocket = new Socket("127.0.0.1", 5091);
            Socket heartbeatSocket2 = new Socket ("127.0.0.1", 5092);

            //initialization of variables
            client = new SkeletonTCP(heartbeatSocket, heartbeatSocket2 );
            outputStream = new ObjectOutputStream(socket.getOutputStream());
            inputStream = new ObjectInputStream(socket.getInputStream());



            System.out.println("Client: start receiving");
            // Read a line of text from the server
            Date serverDate = (Date) inputStream.readObject();
            System.out.println("Received from server: " + serverDate);

            // Send a response back to the server
            outputStream.writeObject("ok ava");
            outputStream.flush();

            primaryStage.setFullScreen(true);
            primaryStage.setTitle("Login");
            LoginWindow loginWindow = new LoginWindow(primaryStage);
            loginWindow.setFullScreen(true);
            loginWindow.show();

        } catch (Exception e) {
            System.out.println("[System] Server failed: " + e);
            e.printStackTrace();
        }

    }



    public static String getSubstringBeforeApostrophe(String input) {
        int index = input.indexOf('\'');
        if (index != -1) {
            return input.substring(0, index);
        }
        return input;
    }


    public class Lobby extends Stage {
        String nickname;

        public  Lobby(Stage stage, String nickname) throws RemoteException, InterruptedException{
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

            try{
                gameManager = getGameManager();
            }catch (Exception e){
                e.printStackTrace();
            }

            //gameNames.add(gameManager.toString());

            Button createButton = new Button("Create Game");
            Button exitButton = new Button("Exit Game");
            exitButton.setDisable(true);
            Button startButton = new Button("Start Game");

            EventHandler<ActionEvent> exitButtonHandler = event -> {
                System.out.println("Button exit clicked!");
                try {

                    outputStream.writeObject("exitGame");
                    outputStream.flush();
                    outputStream.writeObject(id);
                    outputStream.flush();
                    outputStream.writeObject(nickname);
                    outputStream.flush();

                    handleResponse(inputStream.readObject());

                    id.set(-1);
                    createButton.setDisable(false);
                    exitButton.setDisable(true);
                    System.out.println(id);
                } catch (GameAlreadyStartedException | IOException | ClassNotFoundException e) {
                    System.out.println(e.getMessage());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            };

            EventHandler<ActionEvent> createButtonHandler = event -> {
                System.out.println("Button create clicked!");
                try {

                    outputStream.writeObject("createGame");//nogames, alreadyjoined, gameisfull
                    outputStream.flush();
                    outputStream.writeObject(nickname);
                    outputStream.flush();


                    int selectedId = (int) handleResponse(inputStream.readObject());

                    id.set(selectedId);

                    gameController = getGameManager().findGameControllerByGameId(id.intValue());

                    ColorChooserWindow colorChooser = new ColorChooserWindow(stage,nickname, selectedId);
                    colorChooser.show();
                    createButton.setDisable(true);
                    exitButton.setDisable(false);
                    System.out.println(id);
                } catch (RemoteException e) {
                    System.out.println(e.getMessage());
                } catch (IOException e) {
                    throw new RuntimeException(e);
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            };


            EventHandler<ActionEvent> startButtonHandler = event -> {
                System.out.println("Button start clicked!");
                try {
                    startButton.setDisable(true);

                    outputStream.writeObject("startGame");
                    outputStream.flush();
                    outputStream.writeObject(nickname);
                    outputStream.flush();

                    handleResponse(inputStream.readObject());

                } catch (RemoteException | NotTheHostException | NotEnoughPlayersException |
                         NoPlayersInitializedException | NullPointerException e) {
                    startButton.setDisable(false);
                    System.out.println(e.getMessage());
                    e.printStackTrace();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            };



            createButton.setOnAction(createButtonHandler);
            startButton.setOnAction(startButtonHandler);
            exitButton.setOnAction(exitButtonHandler);

            Thread thread = new Thread(() -> {
                label:
                while (true) {
                    try {
                        if (getGameManager().findGameById(id.intValue()) != null) {
                            try {
                                if (getGameManager().findGameById(id.intValue()).isStarted()) {
                                    Platform.runLater(() -> {
                                        try {
                                            gameController = getGameManager().findGameControllerByGameId(id.intValue());
                                        } catch (RemoteException e) {
                                            throw new RuntimeException(e);
                                        } catch (Exception e) {
                                            throw new RuntimeException(e);
                                        }
                                        Stage mainGameStage = new Stage();
                                        mainGameStage.setFullScreen(true);
                                        mainGameStage.setTitle("Codex Naturalis");
                                        try {
                                            MainGame mainGame = new MainGame(mainGameStage, nickname);
                                            stage.close();
                                        } catch (Exception e) {
                                            throw new RuntimeException(e);
                                        }
                                    });
                                    break label;
                                }
                            } catch (RemoteException e) {
                                throw new RuntimeException(e);
                            }
                            try {
                                Thread.sleep(3000);
                            } catch (InterruptedException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    } catch (Exception e) {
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
                                int selectedID = getGameManager().getSelectedGame(findPlayerByNickname(host)).getId();
                                id.set(selectedID);

                                ColorChooserWindow colorChooser = new ColorChooserWindow(stage,nickname, id.intValue());
                                colorChooser.show();

                                outputStream.writeObject("joinGame");//nogames, alreadyjoined, gameisfull
                                outputStream.flush();
                                outputStream.writeObject(selectedID);
                                outputStream.flush();
                                outputStream.writeObject(nickname);
                                outputStream.flush();
                                handleResponse(inputStream.readObject());

                                gameController = getGameManager().findGameControllerByGameId(id.intValue());
                                id.set(getGameManager().getSelectedGame(findPlayerByNickname(host)).getId());
                                createButton.setDisable(true);
                                exitButton.setDisable(false);
                                System.out.println(id);
                            } catch (AlreadyJoinedException | GameIsFullException | RemoteException | NoGamesException |
                                     GameAlreadyStartedException | NullPointerException e) {
                                System.out.println(e.getMessage());
                                e.printStackTrace();
                            } catch (Exception e) {
                                throw new RuntimeException(e);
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
            double screenHeight = screenBounds.getHeight()-100;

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
            Image backgroundImage = new Image("tableTop.jpg");

            // Set the background image as the background of the mainPane
            BackgroundImage background = new BackgroundImage(backgroundImage,
                    BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
                    new BackgroundSize(1.0, 1.0, true, true, false, false));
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

        private void gameListUpdater() {
            Thread thread = new Thread(() -> {
                while(true) {
                    try {
                        Platform.runLater(() -> {
                            gameNames.clear();
                            try {
                                ArrayList<Game> games = getGameManager().getGames();
                                for (Game game : games) {
                                    Platform.runLater(()->gameNames.add(game.getHost().getNickname()+"'s game "+game.getPlayers().size()+"/4"));
                                }
                            } catch (NoGamesException e) {
                                games = new ArrayList<>();
                                gameNames.add("Game list is empty.");
                            } catch (RemoteException e) {
                                System.out.println(e.getMessage());
                            } catch (Exception e) {
                                throw new RuntimeException(e);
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

        private String getSubstringBeforeApostrophe(String str) {
            int index = str.indexOf("'");
            return (index == -1) ? str : str.substring(0, index);
        }
    }



    public class ColorChooserWindow extends Stage {
        String nickname;
        int id;

        public ColorChooserWindow(Stage owner, String nickname, int id) throws Exception {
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
            for(main.java.server.model.game.Color c: getGameManager().findGameById(id).getAvailableColors()){
                switch (c){
                    case RED -> buttons.add(createColorButton(Color.RED, nickname, owner, id));
                    case BLUE -> buttons.add(createColorButton(Color.BLUE, nickname, owner, id));
                    case YELLOW -> buttons.add(createColorButton(Color.YELLOW, nickname, owner, id));
                    case GREEN -> buttons.add(createColorButton(Color.GREEN, nickname, owner, id));
                }
            }

            HBox root = new HBox();
            for(Button b: buttons){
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
                double updatedX = bounds.getMaxX() - bounds.getWidth()*0.5 - (root.getChildren().size()*60 + 20)*0.5;
                setX(updatedX);
            });
        }

        private Button createColorButton(Color color, String nickname, Stage stage, int id) {
            Button button = new Button();
            final main.java.server.model.game.Color[] playerColor = new main.java.server.model.game.Color[1];
            button.setStyle("-fx-background-color: " + toRGBCode(color) + ";");
            button.setOnAction(event -> {
                // Handle color selection
                System.out.println("Selected color: " + color);
                if(color.getRed()==1){
                    playerColor[0] = main.java.server.model.game.Color.RED;
                } else if (color.getBlue()==1) {
                    playerColor[0] = main.java.server.model.game.Color.BLUE;
                }else if (color.getGreen()==0.5019608){
                    playerColor[0] = main.java.server.model.game.Color.GREEN;
                }else{
                    playerColor[0] = main.java.server.model.game.Color.YELLOW;
                }
                try {

                    setColor(id, nickname, playerColor[0].getAbbreviation());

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
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                    close();
                } catch (BlackColorException e) {
                    throw new RuntimeException(e);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

            });
            button.setPrefSize(50, 50);
            return button;
        }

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
        public MainGame(Stage stage, String nickname) throws Exception {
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
            resourceLine= new HBox();

            playerHand.setSpacing(5);
            grid.setHgap(5); // Horizontal padding
            grid.setVgap(5); // Vertical padding
            grid.setTranslateX(-screenX/19);

            playerHand.setAlignment(Pos.CENTER);
            grid.setAlignment(Pos.CENTER);

            // Create a GridPane
            drawGridPane(grid,playerHand,nickname, stage);


            topResource = new AtomicReference<>();
            topGold = new AtomicReference<>();
            gold = new HBox(goldLine);
            resource = new HBox(resourceLine);

            topResource.set(getDeckTop("resource", nickname, gold, resource, playerHand,resourceLine, goldLine, stage));
            topGold.set(getDeckTop("gold", nickname, gold, resource, playerHand,resourceLine, goldLine, stage));

            goldLine.setSpacing(50);
            resourceLine.setSpacing(50);
            gold.setSpacing(50);
            resource.setSpacing(50);


            ImageView scoreBoardView = new ImageView(new Image("scoreboard.jpg"));
            scoreBoardView.setViewOrder(10);

            scoreBoardView.fitHeightProperty().bind(scoreBoardPane.heightProperty());
            scoreBoardView.setPreserveRatio(true);
            scoreBoardPane.getChildren().add(scoreBoardView);


            tokenRed.setViewOrder(-1);
            tokenBlue.setViewOrder(-2);
            tokenGreen.setViewOrder(-3);
            tokenYellow.setViewOrder(-4);


            tokenRed.translateXProperty().bind(scoreBoardPane.widthProperty().multiply(0.27)); tokenRed.translateYProperty().bind(scoreBoardPane.heightProperty().multiply(0.925));
            tokenBlue.translateXProperty().bind(scoreBoardPane.widthProperty().multiply(0.27));tokenBlue.translateYProperty().bind(scoreBoardPane.heightProperty().multiply(0.92));
            tokenGreen.translateXProperty().bind(scoreBoardPane.widthProperty().multiply(0.27));tokenGreen.translateYProperty().bind(scoreBoardPane.heightProperty().multiply(0.915));
            tokenYellow.translateXProperty().bind(scoreBoardPane.widthProperty().multiply(0.27));tokenYellow.translateYProperty().bind(scoreBoardPane.heightProperty().multiply(0.91));
            scoreBoardPane.getChildren().addAll(tokenRed, tokenBlue, tokenGreen, tokenYellow);


            VBox chat = createChat(chatArea, nickname);
            VBox chat1 = createChat(chatArea1, nickname);


            HBox objectiveHand = new HBox();
            objectiveHand.setAlignment(Pos.CENTER);

            objectiveHand.setSpacing(5);
            HBox hand = new HBox(playerHand, objectiveHand);
            hand.setAlignment(Pos.CENTER);
            hand.setSpacing(20);
            if(getGameManager().findPlayerByNickname(nickname).getGameState() != Player.GameState.OBJECTIVE) {
                drawHand(playerHand, nickname);
                drawObjectiveHand(objectiveHand, playerHand, nickname);

            }else{
                drawObjectiveHand(objectiveHand, playerHand, nickname);
            }

            drawCommonCards(gold,resource,topGold,topResource,resourceLine, goldLine, nickname, playerHand, stage);

            grid.setPadding(new Insets(80));
            scrollGrid.setContent(grid);
            scrollGrid.setVvalue(1);
            scrollGrid.setStyle("-fx-background-color: transparent; -fx-background: none; -fx-background-image: url('birch-plank.png'); -fx-background-repeat: repeat;");

            scrollGrid.setFitToHeight(true);
            scrollGrid.setFitToWidth(true);
            scrollGrid.setPrefHeight(0.7*screenY);
            grid.setAlignment(Pos.TOP_CENTER);
            HBox chatHand = new HBox(chat, hand);
            chatHand.setSpacing(screenX/18);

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
            Scene scene = new Scene(root, screenX-200, screenY-200);
            stage.setScene(scene);
            stage.show();

            Thread checkEndGame = new Thread(()->{
                while (true){
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    try {


                        if(getGameManager().findGameById(getGameManager().getSelectedGame(findPlayerByNickname(nickname)).getId()).getGameNotifier().isFinalScreen()){
                            Platform.runLater(()->{
                                Stage resultsStage = new Stage();
                                try {
                                    ResultsScreen resultsScreen = new ResultsScreen(resultsStage, nickname);
                                    stage.close();
                                    close();
                                } catch (Exception e) {
                                    throw new RuntimeException(e);
                                }
                            });
                            close();
                        }
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }

                }
            });
            checkEndGame.setDaemon(true);
            checkEndGame.start();
        }

        private void systemPopup(Stage ownerStage, String message) {
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double popupWidth = screenBounds.getWidth() * 0.3;
            // Create a Label to display the message
            Label messageLabel = new Label(message);
            messageLabel.setStyle(
                    "-fx-background-color: white; " +
                            "-fx-padding: 10px; " +
                            "-fx-border-color: black; " +
                            "-fx-border-width: 1px; " +
                            "-fx-background-radius: 10px; " +
                            "-fx-border-radius: 10px;"+
                            "-fx-font-size: 20px;"
            );
            StackPane pane = new StackPane(messageLabel);
            pane.setStyle("-fx-background-color: transparent;");
            pane.setMinWidth(popupWidth);
            pane.setMaxWidth(popupWidth);
            // Create a Popup to display the Label
            Popup popup = new Popup();
            popup.getContent().add(pane);
            popup.setAutoHide(true);

            popup.show(ownerStage);
            popup.setX(ownerStage.getX() + (ownerStage.getWidth() - messageLabel.getWidth()) / 2);
            popup.setY(ownerStage.getY() + (ownerStage.getHeight() - messageLabel.getHeight()) / 2);

            // Create a FadeTransition to fade out the popup after 3 seconds
            FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), messageLabel);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(event -> popup.hide());

            // Create a Timeline to delay the fade out transition
            Timeline delay = new Timeline(new KeyFrame(Duration.seconds(2), e -> fadeOut.play()));
            delay.play();
        }



        private void setupPlayerTabs(TabPane tabPane, String nickname) throws Exception {
            for(Player player: getGameManager().findGameById(getGameManager().getSelectedGame(findPlayerByNickname(nickname)).getId()).getPlayers()){
                GridPane grid = new GridPane();
                Rectangle2D screenBounds = Screen.getPrimary().getBounds();
                grid.setTranslateX(-screenBounds.getWidth()/20);
                grid.setHgap(5);
                grid.setVgap(5);
                grid.setPadding(new Insets(80));
                grid.setAlignment(Pos.TOP_CENTER);
                drawOthersGrid(grid, player.getNickname());
                ScrollPane scrollPane = new ScrollPane(grid);
                scrollPane.setFitToHeight(true);
                scrollPane.setFitToWidth(true);
                Tab playerTab = new Tab(player.getNickname()+"'s area");
                playerTab.setContent(scrollPane);
                playerTab.setClosable(false);
                tabPane.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
                    for (Tab tab : tabPane.getTabs()) {
                        if (tab.getText().matches(".*'s area")) {
                            try {
                                drawOthersGrid(grid, player.getNickname());
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }
                    }
                });
                playerTab.setStyle("-fx-text-color: white ;-fx-background-color: transparent; -fx-background: none; -fx-background-image: url('birch-plank.png'); -fx-background-repeat: repeat;");
                tabPane.getTabs().add(playerTab);
            }
        }

        private void updateTokenPosition(String nickname) throws Exception {
            double[][] coords = {{0.265, 0.925},{0.5,0.925},{0.72,0.925},
                    {0.835,0.825},{0.62,0.825},{0.38,0.825},{0.15,0.825},
                    {0.15, 0.725},{0.38, 0.725},{0.62, 0.725},{0.835, 0.725},
                    {0.835,0.6},{0.62,0.6},{0.38,0.6},{0.15,0.6},
                    {0.15, 0.5},{0.38, 0.5},{0.62, 0.5},{0.835, 0.5},
                    {0.835,0.39},{0.5,0.34},{0.15,0.39},{0.15,0.28},{0.15,0.175},
                    {0.28, 0.09},{0.5, 0.07},{0.72,0.09},
                    {0.835, 0.175},{0.835,0.28},{0.5,0.2}};

            Random random = new Random();
            double lowerBound = -0.008;
            double upperBound = +0.008;


            ArrayList<Player> players = getGameManager().findGameById(getGameManager().getSelectedGame(findPlayerByNickname(nickname)).getId()).getPlayers();
            tokenRed.translateXProperty().unbind(); tokenRed.translateYProperty().unbind();
            tokenBlue.translateXProperty().unbind(); tokenBlue.translateYProperty().unbind();
            tokenGreen.translateXProperty().unbind(); tokenGreen.translateYProperty().unbind();
            tokenYellow.translateXProperty().unbind(); tokenYellow.translateYProperty().unbind();
            for(Player p : players) {
                double deltaX = lowerBound + (upperBound - lowerBound) * random.nextDouble();
                double deltaY = lowerBound + (upperBound - lowerBound) * random.nextDouble();
                int score = p.getScore();
                switch (p.getColor()){
                    case RED:
                        tokenRed.translateXProperty().bind(scoreBoardPane.widthProperty().multiply((coords[score][0]+deltaX)));
                        tokenRed.translateYProperty().bind(scoreBoardPane.heightProperty().multiply((coords[score][1]+deltaY)));
                        break;
                    case BLUE:
                        tokenBlue.translateXProperty().bind(scoreBoardPane.widthProperty().multiply((coords[score][0]+deltaX)));
                        tokenBlue.translateYProperty().bind(scoreBoardPane.heightProperty().multiply((coords[score][1]+(deltaY))));
                        break;
                    case YELLOW:
                        tokenYellow.translateXProperty().bind(scoreBoardPane.widthProperty().multiply((coords[score][0]+deltaX)));
                        tokenYellow.translateYProperty().bind(scoreBoardPane.heightProperty().multiply((coords[score][1]+deltaY)));
                        break;
                    case GREEN:
                        tokenGreen.translateXProperty().bind(scoreBoardPane.widthProperty().multiply((coords[score][0]+deltaX)));
                        tokenGreen.translateYProperty().bind(scoreBoardPane.heightProperty().multiply((coords[score][1]+deltaY)));
                        break;
                }
            }
        }

        private void drawOthersGrid(GridPane grid, String nickname) throws Exception {
            grid.getChildren().clear();
            scrollGrid.setVvalue(1);
            PlayableGrid playableGrid = getGameManager().findPlayerByNickname(nickname).getPlayerArea().getGridOfCards();
            int maxX=0, maxY=0, minX=playableGrid.getWidth(),minY= playableGrid.getHeight();

            for(int i=0;i < playableGrid.getWidth();i++){
                for(int j=0;j < playableGrid.getHeight();j++){
                    if(playableGrid.getGrid()[i][j]!=null && j>maxX) maxX=j;
                }
            }
            for(int j=0;j < playableGrid.getHeight();j++){
                for(int i=0;i < playableGrid.getWidth();i++){
                    if(playableGrid.getGrid()[i][j]!=null && i>maxY) maxY=i;
                }
            }
            for(int i=playableGrid.getWidth()-1;i >=0 ;i--){
                for(int j=playableGrid.getHeight()-1;j >=0 ;j--){
                    if(playableGrid.getGrid()[i][j]!=null && j<minX) minX=j;
                }
            }
            for(int j=playableGrid.getHeight()-1;j >=0 ;j--){
                for(int i=playableGrid.getWidth()-1;i >=0 ;i--){
                    if(playableGrid.getGrid()[i][j]!=null && i<minY) minY=i;
                }
            }

            if(maxX < minX){
                minX = maxX = (playableGrid.getWidth()/2)-1;
                minY = maxY = (playableGrid.getHeight()/2)-1;
            }



            for (int i = maxX+1;i>=minX-1; i--) {
                for (int j=maxY+1;j>=minY-1;j--) {
                    Pane pane = new Pane();
                    pane.setPrefSize(paneX, paneY);
                    pane.setMinSize(paneX, paneY);
                    pane.setStyle("-fx-background-color: transparent;");
                    pane.setViewOrder(100);

                    int finalI = i-49;
                    int finalJ = (j-49)*-1;

                    if(playableGrid.getCardByCoords(finalI, finalJ)!=null){
                        pane.getChildren().clear();
                        addCardToPane(pane, playableGrid.getCardByCoords(finalI, finalJ));
                    }
                    grid.add(pane, i, j);
                }
            }
        }



        private void drawGridPane(GridPane grid, HBox playerHand, String nickname, Stage stage) throws Exception {
            grid.getChildren().clear();
            scrollGrid.setVvalue(1);
            PlayableGrid playableGrid = getGameManager().findPlayerByNickname(nickname).getPlayerArea().getGridOfCards();
            int maxX=0, maxY=0, minX=playableGrid.getWidth(),minY= playableGrid.getHeight();

            for(int i=0;i < playableGrid.getWidth();i++){
                for(int j=0;j < playableGrid.getHeight();j++){
                    if(playableGrid.getGrid()[i][j]!=null && j>maxX) maxX=j;
                }
            }
            for(int j=0;j < playableGrid.getHeight();j++){
                for(int i=0;i < playableGrid.getWidth();i++){
                    if(playableGrid.getGrid()[i][j]!=null && i>maxY) maxY=i;
                }
            }
            for(int i=playableGrid.getWidth()-1;i >=0 ;i--){
                for(int j=playableGrid.getHeight()-1;j >=0 ;j--){
                    if(playableGrid.getGrid()[i][j]!=null && j<minX) minX=j;
                }
            }
            for(int j=playableGrid.getHeight()-1;j >=0 ;j--){
                for(int i=playableGrid.getWidth()-1;i >=0 ;i--){
                    if(playableGrid.getGrid()[i][j]!=null && i<minY) minY=i;
                }
            }

            if(maxX < minX){
                minX = maxX = (playableGrid.getWidth()/2)-1;
                minY = maxY = (playableGrid.getHeight()/2)-1;
            }

            for (int i = maxX+1;i>=minX-1; i--) {
                for (int j=maxY+1;j>=minY-1;j--) {
                    Pane pane = new Pane();
                    pane.setPrefSize(paneX, paneY);
                    pane.setMinSize(paneX, paneY);
                    pane.setStyle("-fx-background-color: rgba(255, 255, 255, 0.5);"); // Sets background color to grey with 50% opacity
                    pane.setViewOrder(100);

                    int finalI = i-49;
                    int finalJ = (j-49)*-1;

                    if(playableGrid.getCardByCoords(finalI, finalJ)!=null){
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
                            if ((finalI%2!=0 && finalJ%2!=0) || (finalI%2==0 && finalJ%2==0)) {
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
                                        } catch (Exception e) {
                                            throw new RuntimeException(e);
                                        }
                                    }else{
                                        systemPopup(stage, "Place the starter card in the middle.");
                                    }
                                } else {
                                    try {
                                        if (!client.isTurnFlag()) {
                                            systemPopup(stage, "It is not your turn.");

                                        }
                                        else if (!client.isPlaceFlag()) {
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
                                    } catch (Exception e) {
                                        throw new RuntimeException(e);
                                    }

                                    try {
                                        client.drawPlayingScreen(getGameManager().findPlayerByNickname(nickname), getGameManager().findGameById(getGameManager().getSelectedGame(findPlayerByNickname(nickname)).getId()));
                                    } catch (RemoteException e) {
                                        throw new RuntimeException(e);
                                    } catch (Exception e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            }else{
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

        public VBox createChat(TextArea chatArea, String nickname) {
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();


            chatArea.setEditable(false);

            TextField inputField = new TextField();
            inputField.setPromptText("Type a message...");
            inputField.setPrefWidth((screenBounds.getWidth() / 4));

            Button sendButton = new Button("Send");
            sendButton.setOnAction(e -> sendMessage(inputField, chatArea, nickname));
            loadMessages(CHAT_FILE, chatArea, nickname);
            startFileWatcher(CHAT_FILE, chatArea, nickname);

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


        public void addCardToPane(Pane pane, PlayableCard droppedCard) {
            int cardId = droppedCard.getPlayingCard().getId();
            int[] numCardPlaced = new int[]{droppedCard.getOrderOfPlacing()};


            String cardImagePath = "";
            if(!droppedCard.getPlayingCard().isSide()){
                if (cardId < 10) {
                    cardImagePath = "file:main/resources/Cards/Fronts/00" + cardId + ".png";
                } else if (cardId < 100) {
                    cardImagePath = "file:main/resources/Cards/Fronts/0" + cardId + ".png";
                } else {
                    cardImagePath = "file:main/resources/Cards/Fronts/" + cardId + ".png";
                }
            }else {

                if(cardId<11){
                    cardImagePath = "file:main/resources/Cards/Backs/001.png";
                }else if(cardId<21){
                    cardImagePath = "file:main/resources/Cards/Backs/011.png";
                }else if(cardId<31){
                    cardImagePath = "file:main/resources/Cards/Backs/021.png";
                }else if(cardId<41){
                    cardImagePath = "file:main/resources/Cards/Backs/031.png";
                }else if(cardId<51){
                    cardImagePath = "file:main/resources/Cards/Backs/041.png";
                }else if(cardId<61){
                    cardImagePath = "file:main/resources/Cards/Backs/051.png";
                }else if(cardId<71){
                    cardImagePath = "file:main/resources/Cards/Backs/061.png";
                }else if(cardId<81){
                    cardImagePath = "file:main/resources/Cards/Backs/071.png";
                }else if(cardId<87){
                    cardImagePath = "file:main/resources/Cards/Backs/0"+ cardId+".png";
                }else if(cardId<102){
                    cardImagePath = "file:main/resources/Cards/Backs/087.png";
                }else {
                    cardImagePath = "file:main/resources/Cards/Backs/"+cardId+".png";
                }
            }



            ImageView imageView = new ImageView(new Image(cardImagePath, cardX, cardY, false, false));
            imageView.setFitWidth(cardX);
            imageView.setFitHeight(cardY);
            imageView.setPreserveRatio(true);

            // Create CardView containing the ImageView
            CardView cardView = new CardView(droppedCard, imageView);

            // Add the CardView to the pane
            pane.getChildren().add(cardView);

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

        public StackPane getDeckTop(String deckType, String nickname, HBox gold, HBox resource, HBox playerHand, HBox resourceLine, HBox goldLine, Stage stage) throws Exception {
            ImageView imageView;

            Image image = null;
            switch (deckType){
                case "gold":
                    Deck<GoldCard> goldDeck = getGameManager().findGameById(getGameManager().getSelectedGame(findPlayerByNickname(nickname)).getId()).getCommonArea().getGoldDeck();
                    GoldCard topGold = goldDeck.getCards().get(goldDeck.getIndexOfTheHeadCard());
                    switch (topGold.getKingdom()){
                        case MUSHROOM -> image = new Image("file:main/resources/Cards/Backs/041.png");
                        case PLANT -> image = new Image("file:main/resources/Cards/Backs/051.png");
                        case ANIMAL -> image = new Image("file:main/resources/Cards/Backs/061.png");
                        case INSECT -> image = new Image("file:main/resources/Cards/Backs/071.png");
                    }
                    imageView = new ImageView();
                    break;
                case "resource":
                    Deck<ResourceCard> resourceDeck = getGameManager().findGameById(getGameManager().getSelectedGame(findPlayerByNickname(nickname)).getId()).getCommonArea().getResourceDeck();
                    ResourceCard topRes = resourceDeck.getCards().get(resourceDeck.getIndexOfTheHeadCard());
                    switch (topRes.getKingdom()){
                        case MUSHROOM -> image = new Image("file:main/resources/Cards/Backs/001.png");
                        case PLANT -> image = new Image("file:main/resources/Cards/Backs/011.png");
                        case ANIMAL -> image = new Image("file:main/resources/Cards/Backs/021.png");
                        case INSECT -> image = new Image("file:main/resources/Cards/Backs/031.png");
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
            Rectangle bottomBorder = new Rectangle(cardX+10, 10, Color.DARKGREEN);

            // StackPane to hold the image and the borders
            StackPane stackPane = new StackPane();
            stackPane.getChildren().addAll( rightBorder, bottomBorder, imageView);

            // Adjust border positions
            StackPane.setMargin(rightBorder, new Insets(0, 0, 0, cardX-15));
            StackPane.setMargin(bottomBorder, new Insets(cardY-3, 0, 0, 0));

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
            finalImageView[0].setOnMouseClicked(mouseEvent->{
                try {
                    if (!client.isTurnFlag())  systemPopup(stage, "It is not your turn.");
                    else if (!client.isDrawFlag()) systemPopup(stage, "Place a card before drawing");
                    else {
                        if(deckType=="resource"){
                            gameController.drawDeckCard("resource", nickname);
                            StackPane newDeckTop = getDeckTop("resource", nickname, gold, resource, playerHand, resourceLine, goldLine, stage);
                            playerHand.getChildren().clear();
                            drawHand(playerHand, nickname);
                            resource.getChildren().clear();
                            resource.getChildren().addAll(newDeckTop, resourceLine);
                        }else{
                            gameController.drawDeckCard("gold", nickname);
                            StackPane newDeckTop = getDeckTop("gold", nickname, gold, resource, playerHand, resourceLine, goldLine, stage);
                            playerHand.getChildren().clear();
                            drawHand(playerHand, nickname);
                            gold.getChildren().clear();
                            gold.getChildren().addAll(newDeckTop, goldLine);
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            return stackPane;

            //return finalImageView[0];
        }


        public void drawCommonCards(HBox gold, HBox resource, AtomicReference<StackPane> topGold, AtomicReference<StackPane> topResource, HBox resourceLine, HBox goldLine, String nickname, HBox playerHand, Stage stage) throws Exception {
            ArrayList<GoldCard> commonGolds = getGameManager().findGameById(getGameManager().getSelectedGame(findPlayerByNickname(nickname)).getId()).getCommonArea().getCommonGoldCardsAsList();
            ArrayList<ResourceCard> commonResources = getGameManager().findGameById(getGameManager().getSelectedGame(findPlayerByNickname(nickname)).getId()).getCommonArea().getCommonResourceCardsAsList();
            goldLine.getChildren().clear();
            resourceLine.getChildren().clear();
            topGold.set(getDeckTop("gold", nickname, gold, resource, playerHand, resourceLine, goldLine, stage));
            topResource.set(getDeckTop("resource", nickname, gold, resource, playerHand, resourceLine, goldLine, stage));

            for (GoldCard goldCard : commonGolds) {
                int cardId = goldCard.getId();
                String cardImagePath;
                if (cardId < 10) {
                    cardImagePath = "file:main/resources/Cards/Fronts/00" + cardId + ".png";
                } else if (cardId < 100) {
                    cardImagePath = "file:main/resources/Cards/Fronts/0" + cardId + ".png";
                } else {
                    cardImagePath = "file:main/resources/Cards/Fronts/" + cardId + ".png";
                }
                Image cardImage = new Image(cardImagePath, cardX, cardY, false, false);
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
                    } catch (Exception e) {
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
                    cardImagePath = "file:main/resources/Cards/Fronts/00" + cardId + ".png";
                } else if (cardId < 100) {
                    cardImagePath = "file:main/resources/Cards/Fronts/0" + cardId + ".png";
                } else {
                    cardImagePath = "file:main/resources/Cards/Fronts/" + cardId + ".png";
                }
                Image cardImage = new Image(cardImagePath, cardX, cardY, false, false);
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
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            }
            resource.getChildren().clear();
            resource.getChildren().addAll(topResource.get(), resourceLine);
        }


        public void drawObjectiveHand(HBox objectiveHand, HBox playerHand, String nickname) throws Exception {
            ArrayList<ObjectiveCard> hand = getGameManager().findPlayerByNickname(nickname).getObjectiveCards();
            for(ObjectiveCard oc: hand){
                int cardId = oc.getId();
                String cardImagePath = "";
                if(cardId<10){
                    cardImagePath = "file:main/resources/Cards/Fronts/00"+cardId+".png";
                }else if(cardId<100){
                    cardImagePath = "file:main/resources/Cards/Fronts/0"+cardId+".png";
                }else {
                    cardImagePath = "file:main/resources/Cards/Fronts/"+cardId+".png";
                }
                Image cardImage = new Image(cardImagePath,cardX,cardY,false,false);
                ImageView card = new ImageView(cardImage);
                objectiveHand.getChildren().add(card);

                if(hand.size()>1){
                    card.setOnMouseEntered(mouseEvent -> {
                        card.setCursor(Cursor.HAND);
                    });
                }

                card.setOnMouseClicked(mouseEvent -> {
                    if(hand.size()>1){
                        try {
                            gameController.chooseObjective(hand.indexOf(oc),nickname);
                            objectiveHand.getChildren().clear();
                            drawHand(playerHand, nickname);
                            drawObjectiveHand(objectiveHand, playerHand, nickname);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }else{
                        card.setCursor(Cursor.DEFAULT);
                    }
                });

            }
        }

        public void drawHand(HBox playerHand, String nickname) throws Exception {
            playerHand.getChildren().clear();
            ArrayList<Object> hand = getGameManager().findPlayerByNickname(nickname).getObjectHand().getCardsAsList();
            for(Object rc: hand){
                // replace with your image file path
                int cardId = ((PlayableCard)rc).getPlayingCard().getId();
                String cardImagePath = "";
                if(!((PlayableCard) rc).getPlayingCard().isSide()){
                    if(cardId<10){
                        cardImagePath = "file:main/resources/Cards/Fronts/00"+cardId+".png";
                    }else if(cardId<100){
                        cardImagePath = "file:main/resources/Cards/Fronts/0"+cardId+".png";
                    }else {
                        cardImagePath = "file:main/resources/Cards/Fronts/"+cardId+".png";
                    }
                }else{
                    if(cardId<11){
                        cardImagePath = "file:main/resources/Cards/Backs/001.png";
                    }else if(cardId<21){
                        cardImagePath = "file:main/resources/Cards/Backs/011.png";
                    }else if(cardId<31){
                        cardImagePath = "file:main/resources/Cards/Backs/021.png";
                    }else if(cardId<41){
                        cardImagePath = "file:main/resources/Cards/Backs/031.png";
                    }else if(cardId<51){
                        cardImagePath = "file:main/resources/Cards/Backs/041.png";
                    }else if(cardId<61){
                        cardImagePath = "file:main/resources/Cards/Backs/051.png";
                    }else if(cardId<71){
                        cardImagePath = "file:main/resources/Cards/Backs/061.png";
                    }else if(cardId<81){
                        cardImagePath = "file:main/resources/Cards/Backs/071.png";
                    }else if(cardId<87){
                        cardImagePath = "file:main/resources/Cards/Backs/0"+ cardId+".png";
                    }else if(cardId<102){
                        cardImagePath = "file:main/resources/Cards/Backs/087.png";
                    }else {
                        cardImagePath = "file:main/resources/Cards/Backs/"+cardId+".png";
                    }
                }
                Image cardImage = new Image(cardImagePath,cardX,cardY,false,false);
                CardView card = new CardView ((PlayableCard)rc, new ImageView(cardImage));
                card.getImageView().setFitWidth(cardX);
                card.getImageView().setFitHeight(cardY);
                playerHand.getChildren().add(card);

                card.setOnMouseEntered(mouseEvent -> {
                    card.setCursor(Cursor.HAND);
                });


                card.setOnMouseClicked(mouseEvent -> {
                    try {
                        gameController.flipCard(nickname, card.getAssociatedObject().getPlayingCard().getId());//todo check
                        drawHand(playerHand,nickname);
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });

                card.setOnDragDetected(event -> {
                    String serializedCard = new Gson().toJson((PlayableCard)rc);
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

        public class CardView extends StackPane {
            private PlayableCard playableCard;
            private ImageView imageView;

            public CardView(PlayableCard playableCard, ImageView imageView) {
                this.playableCard = playableCard;
                this.imageView = imageView;
                getChildren().add(imageView);
            }

            public PlayableCard getAssociatedObject() {
                return playableCard;
            }
            public ImageView getImageView(){
                return imageView;
            }
        }

        private void sendMessage(TextField inputField, TextArea chatArea, String nickname) {
            String message = inputField.getText().trim();
            if (!message.isEmpty()) {
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(CHAT_FILE, true))) {
                    writer.write(nickname+": "+message);
                    writer.newLine();
                    inputField.clear();
                    loadMessages(CHAT_FILE,chatArea, nickname); // Update chat area immediately after sending a message
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        private void loadMessages(String filePath,TextArea chatArea, String nickname) {
            try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
                List<String> lines = reader.lines().collect(Collectors.toList());
                Platform.runLater(() -> {
                    chatArea.clear();
                    lines.forEach(line -> chatArea.appendText(line+ "\n"));
                    chatArea.setScrollTop(Double.MAX_VALUE); // Scroll to the bottom
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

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

                                    loadMessages(filePath,chatArea, nickname);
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


    private class LoginWindow extends Stage {

        public LoginWindow(Stage primaryStage){

            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getBounds();
            double screenWidth = bounds.getWidth();
            double screenHeight = bounds.getHeight();

            File file = new File("main/resources/loginBackground.jpg");
            String imageUrl = file.toURI().toString();
            Image backgroundImage = new Image(imageUrl);


            // Create a background image
            BackgroundSize backgroundSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true);
            BackgroundImage backgroundImg = new BackgroundImage(backgroundImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize);
            Background background = new Background(backgroundImg);
            Background transparentBackground = new Background(new BackgroundFill(Color.TRANSPARENT, CornerRadii.EMPTY, Insets.EMPTY));


            // Create a background with the image


            // Create the image view
            Image image = new Image("codexlogo1.png");
            ImageView imageView = new ImageView(image);

            // Bind image dimensions to stage dimensions for resizing
            imageView.setFitWidth(screenWidth/1.5);
            imageView.setFitHeight(screenHeight/1.5);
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

                    outputStream.writeObject("setNickname");
                    outputStream.flush();
                    outputStream.writeObject(nickname);
                    outputStream.flush();
                    handleResponse(inputStream.readObject());


                    System.out.println("Logged in with nickname: " + nickname);
                    Stage lobbyStage = new Stage();
                    lobbyStage.setTitle("Lobby");
                    Lobby lobby = new Lobby(lobbyStage, nickname);
                    close();
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }catch (NicknameAlreadyTakenException e){
                    systemPopup(primaryStage, e.getMessage());
                    loginButton.setDisable(false);
                } catch (CrashedPlayerReturnException e) {
                    try{
                        Player.GameState gamestate = getGameManager().findPlayerByNickname(nickname).getGameState();
                        switch (gamestate){
                            case Player.GameState.LOBBY, Player.GameState.ENDED:
                                Stage lobbyStage = new Stage();
                                lobbyStage.setTitle("Lobby");
                                Lobby lobby = new Lobby(lobbyStage, nickname);
                                primaryStage.close();
                            case Player.GameState.STARTERCARD, Player.GameState.OBJECTIVE, Player.GameState.MAINGAME, Player.GameState.MIDTURN:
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
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }

                } catch (IOException e) {
                    throw new RuntimeException(e);
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException(e);
                } catch (Exception e) {
                    throw new RuntimeException(e);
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
            textAndButton.getChildren().addAll(nameTextField,loginButton);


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

        private void systemPopup(Stage ownerStage, String message) {
            // Create a Label to display the message
            Label messageLabel = new Label(message);
            messageLabel.setStyle(
                    "-fx-background-color: white; " +
                            "-fx-padding: 10px; " +
                            "-fx-border-color: black; " +
                            "-fx-border-width: 1px; " +
                            "-fx-background-radius: 10px; " +
                            "-fx-border-radius: 10px;"+
                            "-fx-font-size: 20px;"
            );

            // Create a StackPane to hold the Label
            StackPane pane = new StackPane(messageLabel);
            pane.setStyle("-fx-background-color: transparent;");

            // Create a Popup to display the Label
            Popup popup = new Popup();
            popup.getContent().add(pane);
            popup.setAutoHide(true);

            // Show the popup
            popup.show(ownerStage);

            // Position the popup
            double popupWidth = 300; // Fixed width for the popup
            pane.setMinWidth(popupWidth);
            pane.setMaxWidth(popupWidth);

            // Use the layout bounds to get the proper size after it is laid out
            Platform.runLater(() -> {
                double x = ownerStage.getX() + (ownerStage.getWidth() - pane.getWidth()) / 2;
                double y = ownerStage.getY() + (ownerStage.getHeight() - pane.getHeight()) / 2;
                popup.setX(x);
                popup.setY(y);
            });

            // Create a FadeTransition to fade out the popup after 3 seconds
            FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), pane);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(event -> popup.hide());

            // Create a Timeline to delay the fade-out transition
            Timeline delay = new Timeline(new KeyFrame(Duration.seconds(2), e -> fadeOut.play()));
            delay.play();
        }

    }

    public class ResultsScreen extends Stage{
        private static final double ASPECT_RATIO = 9.0 / 16.0;
        public ResultsScreen(Stage stage, String nickname) throws Exception {
            Screen screen = Screen.getPrimary();
            // Half of the screen width for the medals
            double screenWidth = screen.getBounds().getWidth();  // Width of the scene
            double screenHeight = screen.getBounds().getHeight();  // Height of the scene
            double medalWidth = screenWidth / 5;  // Half the screen width divided by 4 medals
            double medalHeight = medalWidth / ASPECT_RATIO;  // Maintain 9:16 aspect ratio

            ArrayList<Player> playerList = getGameManager().findGameById(getGameManager().getSelectedGame(findPlayerByNickname(nickname)).getId()).getPlayers();
            Collections.sort(playerList, new PlayerComparator());
            ArrayList<String> nickPodium = new ArrayList<>();
            for(int i=0;i<playerList.size();i++){
                nickPodium.add(playerList.get(i).getNickname());
            }
            for(int i=0;i<=4-playerList.size();i++){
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
                    new Image("tableTop.jpg", screenWidth, screenHeight, false, true),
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

        private class PlayerComparator implements Comparator<Player> {
            @Override
            public int compare(Player p1, Player p2) {
                return p2.getScore().compareTo(p1.getScore());
            }
        }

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




    private synchronized static Player findPlayerByNickname(String nick) throws Exception {
        outputStream.writeObject("findPlayerByNickname");
        outputStream.flush();
        outputStream.writeObject(nick);
        outputStream.flush();

        Hand<PlayableCard> hand = new Hand<>(50);
        Hand<ObjectiveCard> oh = new Hand<>(50);


        main.java.server.model.game.Color color = (main.java.server.model.game.Color) handleResponse(inputStream.readObject());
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


    private synchronized static Game findGameById(int idd) throws Exception {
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

    private synchronized static GameManager getGameManager() throws Exception {
        outputStream.writeObject("drawLobby");
        outputStream.flush();
        GameManager gameManager = new GameManager();
        ArrayList<Game> games = new ArrayList<>();
        ArrayList<Integer> ids = new ArrayList<>();
        ArrayList<Player> allPlayers = new ArrayList<>();

        System.out.println("getting gamesize...");
        int gamesize = (int) handleResponse(inputStream.readObject());
        System.out.println("Game size received: " + gamesize);

        System.out.println("getting allPlayersSize...");
        int allPlayersSize = (int) handleResponse(inputStream.readObject());
        System.out.println("All players size received: " + allPlayersSize);

        for (int i = 0; i < allPlayersSize; i++) {
            allPlayers.add((Player) handleResponse(inputStream.readObject()));
            System.out.println("Received player " + (i + 1) + ": " + allPlayers.get(i));
        }

        System.out.println("Received all players.");

        for (int i = 0; i < gamesize; i++) {
            ids.add((int) handleResponse(inputStream.readObject()));
            System.out.println("Received game ID " + (i + 1) + ": " + ids.get(i));
        }

        System.out.println("Received all game IDs.");

        HashMap<Player, Game> selectedGame = new HashMap<>();
        HashMap<GameControllerInterface, Game> gameControllerGameMap = new HashMap<>();

        if (gamesize != 0) {
            selectedGame = (HashMap<Player, Game>) handleResponse(inputStream.readObject());
            System.out.println("Received selectedGame: " + selectedGame);

            gameControllerGameMap = (HashMap<GameControllerInterface, Game>) handleResponse(inputStream.readObject());
            System.out.println("Received gameControllerGameMap: " + gameControllerGameMap);

            gameManager = (GameManager) handleResponse(inputStream.readObject());
            System.out.println("Received gameManager: " + gameManager);
        }

        gameManager.setAllPlayers(allPlayers);
        gameManager.setSelectedGame(selectedGame);
        gameManager.setGameControllerGameMap(gameControllerGameMap);

        for (int i = 0; i < gamesize; i++) {
            games.add(findGameById(ids.get(i)));
            System.out.println("Added game " + (i + 1) + ": " + games.get(i));
        }

        gameManager.setGames(games);
        System.out.println("GameManager setup complete.");
        return gameManager;
    }


    private synchronized static void setColor(int id, String nickname, String color) throws Exception {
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

    public static void main(String[] args) {
        launch(args);
    }
}

