package main.java.view;
import com.google.gson.Gson;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.ClipboardContent;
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

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Screen;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import main.java.Exceptions.*;
import main.java.client.Skeleton;
import main.java.server.model.card.*;
import main.java.server.model.game.Color;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.game.managecards.Deck;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.remoteInterfaces.GameControllerInterface;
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
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class GUI extends Application {
        public GameManager gameManager;
        ObservableList<String> gameNames = FXCollections.observableArrayList();
        static Registry registry;
        static SkeletonInterface client;
        static GameManagerControllerInterface server;
        static GameControllerInterface gameController;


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

                primaryStage.setFullScreen(true);
                primaryStage.setTitle("Login");
                LoginWindow loginWindow = new LoginWindow(primaryStage);
                loginWindow.setFullScreen(true);
                loginWindow.show();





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
            public Lobby(Stage stage, String nickname) throws RemoteException, InterruptedException {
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
                        gameController = server.getGameManager().findGameControllerByGameId(id.intValue());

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


                Thread thread = new Thread(()->{
                    label:
                    while(true){
                        try {
                            if(server.getGameManager().findGameById(id.intValue())!=null) {
                                try {
                                    if (server.getGameManager().findGameById(id.intValue()).isStarted()) {
                                        Platform.runLater(()->{
                                            Stage mainGameStage = new Stage();
                                            mainGameStage.setFullScreen(true);
                                            mainGameStage.setTitle("Codex Naturalis");
                                            MainGame mainGame = null;
                                            try {
                                                mainGame = new MainGame(mainGameStage, nickname);
                                                stage.close();
                                            } catch (DeckIsFinishedException e) {
                                                throw new RuntimeException(e);
                                            } catch (RemoteException e) {
                                                throw new RuntimeException(e);
                                            } catch (PlayerUndefinedException e) {
                                                throw new RuntimeException(e);
                                            } catch (NotPlaceableException e) {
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
                                    gameController = server.getGameManager().findGameControllerByGameId(id.intValue());
                                    id.set(server.getGameIdFromNickname(host));
                                    createButton.setDisable(true);
                                    exitButton.setDisable(false);
                                    System.out.println(id);
                                } catch (AlreadyJoinedException | GameIsFullException | RemoteException | NoGamesException |
                                         GameAlreadyStartedException | NullPointerException e) {
                                    System.out.println(e.getMessage());
                                    e.printStackTrace();
                                }});
                        }else{
                            System.out.println("You already joined a game.");
                            System.out.println(id);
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
        int selectedCard;
        public MainGame(Stage stage, String nickname) throws DeckIsFinishedException, RemoteException, PlayerUndefinedException, NotPlaceableException {


            final int[] numCardPlaced = {0};
            double screenX = Screen.getPrimary().getBounds().getWidth();
            double screenY = Screen.getPrimary().getBounds().getHeight();

            final int GRID_SIZE = 6;


            GridPane grid = new GridPane();
            TabPane tabPane = new TabPane();
            Tab playerTab = new Tab("Player Area");
            Tab commonTab = new Tab("Common Area");
            HBox playerHand = new HBox();

            HBox goldLine = new HBox();
            HBox resourceLine = new HBox();





            playerHand.setAlignment(Pos.CENTER);
            grid.setAlignment(Pos.CENTER);
            playerHand.setSpacing(5);
            grid.setHgap(5); // Horizontal padding
            grid.setVgap(5); // Vertical padding

            // Create 3 cards in player hand
            drawHand(playerHand,nickname);


            // Create a GridPane
            for (int i = 0; i < GRID_SIZE; i++) {
                for (int j = 0; j < GRID_SIZE; j++) {
                    Pane pane = new Pane();
                    pane.setPrefSize(152, 75);
                    pane.setStyle("-fx-background-color: grey;");
                    pane.setViewOrder(100);

                    pane.setOnDragOver(event -> {
                        if (event.getGestureSource() != pane && event.getDragboard().hasString()) {
                            event.acceptTransferModes(TransferMode.MOVE);
                        }
                        event.consume();
                    });

                    int finalI = i-GRID_SIZE/2;
                    int finalJ = (j-GRID_SIZE/2) * -1;

                    pane.setOnDragDropped(event -> {
                        System.out.println(finalI);
                        System.out.println(finalJ);
                        Dragboard db = event.getDragboard();
                        boolean success = false;
                        if (db.hasString()) {
                            if ((finalI%2!=0 && finalJ%2!=0) || (finalI%2==0 && finalJ%2==0) || finalI+finalJ == 0) {

                                PlayableCard droppedCard = new Gson().fromJson(db.getString(), PlayableCard.class);
                                int cardId = droppedCard.getPlayingCard().getId();
                                if(droppedCard.getPlayingCard().getId()>80 && droppedCard.getPlayingCard().getId()<87){
                                    if((finalI == 0) && (finalJ==0)){
                                    try {
                                        gameController.placeStarterCard(0,nickname,false);
                                        gameController.drawStartingHand(nickname);
                                        drawHand(playerHand,nickname);
                                        addCardToPane(cardId,pane,droppedCard,numCardPlaced);
                                        success=true;
                                    } catch (RemoteException | PlayerUndefinedException | NotPlaceableException |
                                             DeckIsFinishedException | InterruptedException e) {
                                        throw new RuntimeException(e);
                                    }}
                                }else{
                                    try {
                                        gameController.placeCard(selectedCard, nickname, false, finalI, finalJ);
                                        addCardToPane(cardId,pane,droppedCard,numCardPlaced);
                                        success=true;
                                    } catch (RemoteException | PlayerUndefinedException | InterruptedException e) {
                                        throw new RuntimeException(e);
                                    } catch (NotPlaceableException e) {
                                        System.out.println("Invalid placement.");
                                    } catch (GoldCostException e) {
                                        System.out.println("Not enough resources to place gold card.");
                                    }
                                }

                                try {
                                    client.drawPlayingScreen(server.getGameManager().findPlayerByNickname(nickname), server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)));
                                } catch (RemoteException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                        }
                        event.setDropCompleted(success);
                        event.consume();
                    });



                    grid.add(pane, i, j);
                }
            }


            AtomicReference<ImageView> topResource = new AtomicReference<>(getDeckTop("resource", nickname));
            AtomicReference<ImageView> topGold = new AtomicReference<>(getDeckTop("gold", nickname));
            HBox gold = new HBox(topGold.get(), goldLine);
            HBox resource = new HBox(topResource.get(), resourceLine);
            goldLine.setSpacing(50);
            resourceLine.setSpacing(50);
            gold.setSpacing(50);
            resource.setSpacing(50);


            topResource.get().setOnMouseClicked(mouseEvent->{
                try {
                    gameController.drawDeckCard("resource", nickname);
                    topResource.set(getDeckTop("resource", nickname));
                    resource.getChildren().clear();
                    resource.getChildren().addAll(topResource.get(), resourceLine);

                } catch (RemoteException | PlayerUndefinedException | InterruptedException | DeckIsFinishedException e) {
                    throw new RuntimeException(e);
                }
            });

            topGold.get().setOnMouseClicked(mouseEvent -> {
                try {
                    gameController.drawDeckCard("gold", nickname);
                    topGold.set(getDeckTop("gold", nickname));
                    gold.getChildren().clear();
                    gold.getChildren().addAll(topGold.get(), goldLine);
                } catch (RemoteException | PlayerUndefinedException | InterruptedException | DeckIsFinishedException e) {
                    throw new RuntimeException(e);
                }
            });


            drawCommonCards(resourceLine, goldLine, nickname, playerHand);

            VBox playerArea = new VBox(grid, playerHand);
            VBox commonArea = new VBox(resource,gold);
            commonArea.setSpacing(50);
            playerArea.setAlignment(Pos.CENTER);
            playerTab.setContent(playerArea);
            commonTab.setContent(commonArea);
            tabPane.getTabs().addAll(playerTab, commonTab);
            VBox root = new VBox(tabPane);
            root.setAlignment(Pos.TOP_CENTER);
            Scene scene = new Scene(root, screenX-200, screenY-200);
            stage.setScene(scene);
            stage.show();

        }

        public void addCardToPane(int cardId, Pane pane, PlayableCard droppedCard, int[] numCardPlaced){
            String cardImagePath = "";

            if (cardId < 10) {
                cardImagePath = "file:main/resources/Cards/Fronts/00" + cardId + ".png";
            } else if (cardId < 100) {
                cardImagePath = "file:main/resources/Cards/Fronts/0" + cardId + ".png";
            } else {
                cardImagePath = "file:main/resources/Cards/Fronts/" + cardId + ".png";
            }

            ImageView imageView = new ImageView(new Image(cardImagePath, 200, 133, false, false));
            imageView.setFitWidth(200);
            imageView.setFitHeight(133);
            imageView.setPreserveRatio(true);

            // Calculate the center position
            double centerX = (pane.getWidth() - imageView.getFitWidth()) / 2;
            double centerY = (pane.getHeight() - imageView.getFitHeight()) / 2;

            // Set the position of the ImageView

            CardView cardView = new CardView(droppedCard, imageView);
            cardView.setLayoutX(centerX);
            cardView.setLayoutY(centerY);

            numCardPlaced[0]++;
            pane.getChildren().add(cardView);
            pane.setViewOrder(-numCardPlaced[0]);
        }

        public ImageView getDeckTop(String deckType, String nickname) throws RemoteException {
            ImageView imageView;

            Image image = null;
            switch (deckType){
                case "gold":
                    Deck<GoldCard> goldDeck = server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)).getCommonArea().getGoldDeck();
                    GoldCard topGold = goldDeck.getCards().get(goldDeck.getIndexOfTheHeadCard());
                    switch (topGold.getKingdom()){
                        case MUSHROOM -> image = new Image("file:main/resources/Cards/Backs/041.png");
                        case PLANT -> image = new Image("file:main/resources/Cards/Backs/051.png");
                        case ANIMAL -> image = new Image("file:main/resources/Cards/Backs/066.png");
                        case INSECT -> image = new Image("file:main/resources/Cards/Backs/073.png");
                    }
                    imageView = new ImageView();
                    break;
                case "resource":
                    Deck<ResourceCard> resourceDeck = server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)).getCommonArea().getResourceDeck();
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
            imageView.setFitWidth(200);
            imageView.setFitHeight(133);
            return imageView;
        }


        public void drawCommonCards(HBox resourceLine, HBox goldLine, String nickname, HBox playerHand) throws RemoteException {
            ArrayList<GoldCard> commonGolds = server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)).getCommonArea().getCommonGoldCardsAsList();
            ArrayList<ResourceCard> commonResources = server.getGameManager().findGameById(server.getGameIdFromNickname(nickname)).getCommonArea().getCommonResourceCardsAsList();

            for(GoldCard goldCard : commonGolds){
                int cardId = goldCard.getId();
                String cardImagePath;
                if(cardId<10){
                    cardImagePath = "file:main/resources/Cards/Fronts/00"+cardId+".png";
                }else if(cardId<100){
                    cardImagePath = "file:main/resources/Cards/Fronts/0"+cardId+".png";
                }else {
                    cardImagePath = "file:main/resources/Cards/Fronts/"+cardId+".png";
                }
                Image cardImage = new Image(cardImagePath,200,133,false,false);
                PlayableCard playableCard = new PlayableCard(goldCard);
                CardView card = new CardView (playableCard, new ImageView(cardImage));
                card.getImageView().setFitWidth(200);
                card.getImageView().setFitHeight(133);
                goldLine.getChildren().add(card);

                card.setOnMouseEntered(mouseEvent -> {
                    card.setCursor(Cursor.HAND);
                });

                card.setOnMouseClicked(mouseEvent -> {
                    try {
                        gameController.drawCommonCard("Gold", commonGolds.indexOf(goldCard), nickname);
                        goldLine.getChildren().remove(card);
                        goldLine.getChildren().clear();
                        resourceLine.getChildren().clear();
                        playerHand.getChildren().clear();
                        drawHand(playerHand, nickname);
                        drawCommonCards(resourceLine,goldLine,nickname, playerHand);
                    } catch (RemoteException | PlayerUndefinedException | InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                });



            }
            for(ResourceCard resourceCard : commonResources){
                int cardId = resourceCard.getId();
                String cardImagePath;
                if(cardId<10){
                    cardImagePath = "file:main/resources/Cards/Fronts/00"+cardId+".png";
                }else if(cardId<100){
                    cardImagePath = "file:main/resources/Cards/Fronts/0"+cardId+".png";
                }else {
                    cardImagePath = "file:main/resources/Cards/Fronts/"+cardId+".png";
                }
                Image cardImage = new Image(cardImagePath,200,133,false,false);
                PlayableCard playableCard = new PlayableCard(resourceCard);
                CardView card = new CardView (playableCard, new ImageView(cardImage));
                card.getImageView().setFitWidth(200);
                card.getImageView().setFitHeight(133);
                resourceLine.getChildren().add(card);

                card.setOnMouseEntered(mouseEvent -> {
                    card.setCursor(Cursor.HAND);
                });

                card.setOnMouseClicked(mouseEvent -> {
                    try {
                        gameController.drawCommonCard("Resource", commonResources.indexOf(resourceCard), nickname);
                        resourceLine.getChildren().remove(card);
                        goldLine.getChildren().clear();
                        resourceLine.getChildren().clear();
                        playerHand.getChildren().clear();
                        drawHand(playerHand, nickname);
                        drawCommonCards(resourceLine,goldLine,nickname, playerHand);
                    } catch (RemoteException | PlayerUndefinedException | InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                });

            }




        }



        public void drawHand(HBox playerHand, String nickname) throws RemoteException {
            ArrayList<Object> hand = server.getGameManager().findPlayerByNickname(nickname).getObjectHand().getCardsAsList();
            for(Object rc: hand){
                // replace with your image file path
                int cardId = ((PlayableCard)rc).getPlayingCard().getId();
                String cardImagePath = "";
                if(cardId<10){
                    cardImagePath = "file:main/resources/Cards/Fronts/00"+cardId+".png";
                }else if(cardId<100){
                    cardImagePath = "file:main/resources/Cards/Fronts/0"+cardId+".png";
                }else {
                    cardImagePath = "file:main/resources/Cards/Fronts/"+cardId+".png";
                }
                Image cardImage = new Image(cardImagePath,200,133,false,false);
                CardView card = new CardView ((PlayableCard)rc, new ImageView(cardImage));
                card.getImageView().setFitWidth(200);
                card.getImageView().setFitHeight(133);
                playerHand.getChildren().add(card);

                card.setOnMouseEntered(mouseEvent -> {
                    card.setCursor(Cursor.HAND);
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
                } catch (InterruptedException e) {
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

