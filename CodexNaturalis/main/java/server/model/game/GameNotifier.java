package main.java.server.model.game;

import main.java.server.model.card.ObjectiveCard;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class GameNotifier implements Serializable {
    Game game;

    public GameNotifier(Game game) {
        this.game = game;
    }

    void StartOfTheGame (ArrayList<Player> players) throws RemoteException, InterruptedException {
        Iterator<Player> playersIterator = players.iterator();

        while (playersIterator.hasNext()) {
            Player player = playersIterator.next();
            player.getClient().send("THE GAME IS STARTING");
            TimeUnit.SECONDS.sleep(1);
            player.getClient().drawPlayingScreen(player, game );



        }


    }
}
