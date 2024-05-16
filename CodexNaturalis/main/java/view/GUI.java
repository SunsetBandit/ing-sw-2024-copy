package main.java.view;
import com.google.gson.Gson;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Screen;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.ListView;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import main.java.Exceptions.*;
import main.java.client.Skeleton;
import main.java.server.controller.GameController;
import main.java.server.model.card.*;
import main.java.server.model.game.Color;
import main.java.server.model.game.CommonArea;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.game.managecards.Deck;
import main.java.server.model.game.managecards.DeckFromJSON;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlacementCard;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;

import java.io.File;
import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class GUI extends Application {
        public GameManager gameManager;
        ObservableList<String> gameNames = FXCollections.observableArrayList();
        static Registry registry;
        static SkeletonInterface client;
        static GameManagerControllerInterface server;


    static {
        try {
            registry = LocateRegistry.getRegistry(1099);
            server = (GameManagerControllerInterface) registry.lookup("GameManager");
            client = new Skeleton(server);
        } catch (RemoteException | NotBoundException e) {
            throw new RuntimeException(e);
        }
    }

    ArrayList<Game> games;

        public GUI() throws RemoteException, NotBoundException {
        }

        @Override
        public void start(Stage primaryStage) throws NoGamesException, InterruptedException, IOException, DeckIsFinishedException, PlayerUndefinedException, NotPlaceableException {
                /*
                primaryStage.setFullScreen(true);
                primaryStage.setTitle("Login");
                LoginWindow loginWindow = new LoginWindow(primaryStage);
                loginWindow.setFullScreen(true);
                loginWindow.show();
                */

                MainGame mainGame = new MainGame(primaryStage);


        }



    public static String getSubstringBeforeApostrophe(String input) {
        int index = input.indexOf('\'');
        if (index != -1) {
            return input.substring(0, index);
        }
        return input;
    }

    private void gameListUpdater() {
        Thread thread = new Thread(() -> {
            while(true) {
                try {
                    Platform.runLater(() -> {
                        gameNames.clear();
                        try {
                            ArrayList<Game> games = server.getGameManager().getGames();
                            for (Game game : games) {
                                Platform.runLater(()->gameNames.add(game.getHost().getNickname()+"'s game "+game.getPlayers().size()+"/4 id:"+ game.getId()));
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
    public class Lobby extends Stage{
            String nickname;
            public Lobby(Stage stage, String nickname) throws RemoteException {
                AtomicInteger id = new AtomicInteger();
                id.set(-1);
                Parameters params = getParameters();
                List<String> args = params.getRaw();
                this.nickname = nickname;
                ListView<String> gameListView = new ListView<>(gameNames);
                VBox root = new VBox();

                Player client = server.getGameManager().findPlayerByNickname(nickname);
                gameManager = server.getGameManager();
                gameNames.add(gameManager.toString());

                Button createButton = new Button("Create Game");
                Button exitButton = new Button("Exit Game");
                exitButton.setDisable(true);
                Button startButton = new Button("Start Game");

                EventHandler<ActionEvent> exitButtonHandler = event -> {
                    System.out.println("Button exit clicked!");
                    try {
                        server.exitGame(id.intValue(),nickname);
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
                        ColorChooserWindow colorChooser = new ColorChooserWindow(nickname,selectedId);
                        colorChooser.show();
                        createButton.setDisable(true);
                        exitButton.setDisable(false);
                        System.out.println(id);
                    } catch (RemoteException e) {
                        System.out.println(e.getMessage());
                    }
                    // Add your logic for button 1 here
                };
                EventHandler<ActionEvent> startButtonHandler = event -> {
                    System.out.println("Button start clicked!");
                    try {
                        server.startGame(nickname);
                    } catch (RemoteException | NotTheHostException | NotEnoughPlayersException |
                             NoPlayersInitializedException | NullPointerException e) {
                        System.out.println(e.getMessage());
                        e.printStackTrace();
                    }
                    // Add your logic for button 2 here
                };
                createButton.setOnAction(createButtonHandler);
                startButton.setOnAction(startButtonHandler);
                exitButton.setOnAction(exitButtonHandler);

                HBox hbox = new HBox();
                hbox.getChildren().addAll(createButton, exitButton, startButton);
                hbox.setSpacing(10);

                gameListView.setOnMouseClicked(event -> {
                    // Handle the click event here
                    String selectedItem = gameListView.getSelectionModel().getSelectedItem();
                    if(selectedItem!=null){
                        if(id.intValue()==-1){
                            String host = getSubstringBeforeApostrophe(selectedItem);
                            System.out.println("Selected game: " + host);
                            // You can perform actions based on the selected item
                            Platform.runLater(() ->{
                                try {
                                    int selectedID = server.getGameIdFromNickname(host);
                                    ColorChooserWindow colorChooser = new ColorChooserWindow(nickname,selectedID);
                                    colorChooser.show();
                                    server.joinGame(selectedID, nickname);
                                    id.set(server.getGameIdFromNickname(host));
                                    createButton.setDisable(true);
                                    exitButton.setDisable(false);
                                    System.out.println(id);
                                } catch (AlreadyJoinedException | GameIsFullException | RemoteException | NoGamesException |
                                         GameAlreadyStartedException | NullPointerException e) {
                                    System.out.println(e.getMessage());
                                    e.printStackTrace();
                                }});}else{
                            System.out.println("You already joined a game.");System.out.println(id);
                        }
                    }else{
                        System.out.println("Select a valid game.");System.out.println(id);
                    }
                });

                // Set up the root layout
                root.getChildren().addAll(gameListView, hbox);

                // Set up the scene
                Scene lobby = new Scene(root, 300, 200);

                // Set up the stage
                stage.setScene(lobby);
                stage.setTitle("Game Lobby");
                stage.show();

                gameListUpdater();
            }
    }



    private class ColorChooserWindow extends Stage {
        String nickname;
        int id;
        public ColorChooserWindow(String nickname, int id) {
            // Create buttons for each color
            Button redButton = createColorButton(Color.RED);
            Button greenButton = createColorButton(Color.GREEN);
            Button blueButton = createColorButton(Color.BLUE);
            Button yellowButton = createColorButton(Color.YELLOW);
            setTitle("Color picker");
            this.nickname= nickname;
            this.id = id;

            HBox root = new HBox();
            root.getChildren().addAll(redButton, greenButton, blueButton, yellowButton);
            root.setSpacing(10);
            root.setPadding(new Insets(50));

            Scene scene = new Scene(root);
            setScene(scene);

        }

        private Button createColorButton(Color color) {
            Paint paint = switch (color) {
                case RED -> javafx.scene.paint.Color.RED;
                case BLUE -> javafx.scene.paint.Color.BLUE;
                case GREEN -> javafx.scene.paint.Color.GREEN;
                case YELLOW -> javafx.scene.paint.Color.YELLOW;
                default -> javafx.scene.paint.Color.WHITE;
            };
            Rectangle colorRect = new Rectangle(20, 20, paint);
            Button button = new Button("", colorRect);
            button.setOnAction(event -> {
                // Handle color selection
                System.out.println("Selected color: " + color);
                try {
                    server.setColor(id, nickname, color.toString());
                    close();
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                } catch (PlayerUndefinedException e) {
                    throw new RuntimeException(e);
                } catch (ColorAlreadyTakenException e) {
                    System.out.println("color already taken");
                } catch (BlackColorException e) {
                    System.out.println("black color selected: invalid");
                }
                 // Close the color chooser window
            });
            return button;
        }
    }

    private class MainGame extends Stage {
        public MainGame(Stage stage) throws DeckIsFinishedException, RemoteException, PlayerUndefinedException, NotPlaceableException {
            Deck resourceDeck = new DeckFromJSON<>("main/resources/json/resource.json");
            Deck objectiveDeck = new DeckFromJSON<>("main/resources/json/objective.json");
            Deck starterDeck = new DeckFromJSON<>("main/resources/json/starter.json");
            GameManager gameManager = new GameManager();
            CommonArea commonArea = new CommonArea(2,2,2,
                    "main/resources/json/resource.json", "main/resources/json/gold.json",
                    "main/resources/json/starter.json","main/resources/json/objective.json");
            Player player1 = new Player("SunsetBandit", Color.BLUE, commonArea, 6,6,3,2);
            gameManager.addWaitingPlayer(player1);
            StarterCard starterCard = (StarterCard) starterDeck.draw(0);
            ResourceCard resourceCard0 = (ResourceCard) resourceDeck.draw(5);
            ResourceCard resourceCard1 = (ResourceCard) resourceDeck.draw(1);
            ResourceCard resourceCard2 = (ResourceCard) resourceDeck.draw(2);
            ObjectiveCard diagMush = (ObjectiveCard) objectiveDeck.draw(0);
            PlayableCard playableStarter = new PlayableCard(starterCard);
            PlayableCard playableResource = new PlayableCard(resourceCard0);
            PlayableCard playableResource1 = new PlayableCard(resourceCard1);
            PlayableCard playableResource2 = new PlayableCard(resourceCard2);
            CommandLineInterface cli = new CommandLineInterface();
            ArrayList<ObjectiveCard> choiceObj = new ArrayList<>();
            choiceObj.add(diagMush);
            player1.setObjectiveCards(choiceObj);


            Game game1 = new Game();
            GameController gameController = new GameController(game1);
            game1.setCommonArea(commonArea);
            player1.getObjectHand().putCard(playableResource);
            player1.getObjectHand().putCard(playableResource1);
            player1.getObjectHand().putCard(playableResource2);
            game1.addPlayer(player1);
            player1.getPlayerArea().placeStarterCard(playableStarter);

            final int GRID_SIZE = 6;
            GridPane grid = new GridPane();
            HBox playerHand = new HBox();
            playerHand.setAlignment(Pos.CENTER);
            grid.setAlignment(Pos.CENTER);
            playerHand.setSpacing(5);
            grid.setHgap(5); // Horizontal padding
            grid.setVgap(5); // Vertical padding

            // Create 3 cards in player hand
           for(Object rc: player1.getObjectHand().getCardsAsList()){
                 // replace with your image file path
                CardView card = new CardView ((PlayableCard)rc, new ImageView(new Image("file:main/resources/Cards/Fronts/00"+((PlayableCard)rc).getPlayingCard().getId()+".png",150,100,false,false)));
                card.getImageView().setFitWidth(150);
                card.getImageView().setFitHeight(100);


                card.setOnMouseEntered(mouseEvent -> {
                    card.setCursor(Cursor.HAND);
                });


                card.setOnDragDetected(event -> {
                    String serializedCard = new Gson().toJson((PlayableCard)rc);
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
                playerHand.getChildren().add(card);
            }


            // Create 5x5 GridPane
            for (int i = 0; i < GRID_SIZE; i++) {
                for (int j = 0; j < GRID_SIZE; j++) {
                    Pane pane = new Pane();
                    pane.setPrefSize(150, 100);
                    pane.setStyle("-fx-background-color: grey;");
                    pane.setOnDragOver(event -> {
                        if (event.getGestureSource() != pane && event.getDragboard().hasString()) {
                            event.acceptTransferModes(TransferMode.MOVE);
                        }
                        event.consume();
                    });

                    int finalI = i-GRID_SIZE/2;
                    int finalJ = j-GRID_SIZE/2;
                    pane.setOnDragDropped(event -> {
                        Dragboard db = event.getDragboard();
                        boolean success = false;
                        if (db.hasString()) {
                            if((finalI+finalJ)%2 != 0){
                                PlayableCard droppedCard = new Gson().fromJson(db.getString(), PlayableCard.class);
                                ImageView imageView = new ImageView(new Image("file:main/resources/Cards/Fronts/00"+((PlayableCard)droppedCard).getPlayingCard().getId()+".png",150,100,false,false));
                                imageView.setFitWidth(150);imageView.setFitHeight(100);
                                CardView cardView = new CardView(droppedCard, imageView);
                                pane.getChildren().add(cardView);
                                success = true;


                                cli.clear();
                                cli.drawPlayingScreen(player1,game1);
                            }
                        }
                        event.setDropCompleted(success);
                        event.consume();
                    });

                    grid.add(pane, i, j);
                }
            }

            VBox root = new VBox(grid, playerHand);
            root.setAlignment(Pos.CENTER);
            Scene scene = new Scene(root, 1000, 1000);
            stage.setScene(scene);
            stage.show();

        }

        public class CardView extends StackPane {
            private PlayableCard playableCard;
            private ImageView imageView;
            public CardView(PlayableCard playableCard, ImageView imageView) {
                this.playableCard = playableCard;
                this.imageView = imageView;
                getChildren().add(imageView);
            }
            // Getter and setter for associatedObject
            public PlayableCard getAssociatedObject() {
                return playableCard;
            }
            public ImageView getImageView(){
                return imageView;
            }
        }


    }




        private class LoginWindow extends Stage {

        public LoginWindow(Stage primaryStage) {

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
            Background transparentBackground = new Background(new BackgroundFill(javafx.scene.paint.Color.TRANSPARENT, CornerRadii.EMPTY, Insets.EMPTY));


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
                System.out.println("Logged in with nickname: " + nickname);
                try {

                    Stage lobbyStage = new Stage();
                    lobbyStage.setTitle("Lobby");
                    Lobby lobby = new Lobby(lobbyStage, nickname);
                    close();


                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
                try {
                    server.setNickname(nickname,client );
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                } catch (NicknameAlreadyTakenException e) {
                    throw new RuntimeException(e);
                } catch (CrashedPlayerReturnException e) {
                    throw new RuntimeException(e);
                }
                // You can add further logic for login process
            });

            // Layout for login window

            VBox loginLayout = new VBox(10);
            HBox textAndButton = new HBox();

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
    }


    public static void main(String[] args) {
        launch(args);
    }
}

