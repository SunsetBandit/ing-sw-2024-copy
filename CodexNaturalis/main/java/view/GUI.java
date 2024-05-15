package main.java.view;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import main.java.Exceptions.NoGamesException;
import main.java.server.model.game.Color;
import main.java.server.model.game.CommonArea;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;

import java.rmi.AccessException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class GUI extends Application {
        public GameManager gameManager;
        ObservableList<String> gameNames = FXCollections.observableArrayList();
        Registry registry = LocateRegistry.getRegistry(1099);
        GameManagerControllerInterface server = (GameManagerControllerInterface) registry.lookup("GameManager");
        ArrayList<Game> games;
        public GUI() throws RemoteException, NotBoundException {
        }

        @Override
        public void start(Stage primaryStage) throws NoGamesException, InterruptedException, RemoteException {

            ListView<String> gameListView = new ListView<>(gameNames);
            VBox root = new VBox();

            // Set up the ListView

            gameManager = server.getGameManager();
            gameNames.add(gameManager.toString());

            // Set up the root layout
            root.getChildren().addAll(gameListView);

            // Set up the scene
            Scene scene = new Scene(root, 300, 200);

            // Set up the stage
            primaryStage.setScene(scene);
            primaryStage.setTitle("Game Lobby");
            primaryStage.show();
            Thread thread = new Thread(() -> {
                while(true) {
                    try {
                            Platform.runLater(() -> {
                                gameNames.clear();
                                try {
                                    ArrayList<Game> games = server.getGameManager().getGames();
                                    for (Game game : games) {
                                        Platform.runLater(()->gameNames.add(game.getHost().getNickname()));
                                    }
                                } catch (NoGamesException e) {
                                    games = new ArrayList<>();
                                    gameNames.add("Game list is empty.");
                                } catch (RemoteException e) {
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

    public static void main(String[] args) {
        launch(args);
    }
}

