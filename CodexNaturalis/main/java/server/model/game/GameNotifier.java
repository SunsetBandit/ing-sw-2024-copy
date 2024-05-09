package main.java.server.model.game;

import main.java.server.model.card.ObjectiveCard;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class GameNotifier implements Serializable {
    Game game;
    int currentPlayer = 0;
    int readyPlayers = 0;
    boolean endgame = false;
    boolean lastturn= false;

    public GameNotifier(Game game) {
        this.game = game;
    }

    void StartOfTheGame() throws RemoteException, InterruptedException {
        Iterator<Player> playersIterator = game.getPlayers().iterator();
        notifyAll("\nTHE GAME IS STARTING", 1);
        notifyAll("press Enter to play", 0);
    }

    public void Turn() throws RemoteException, InterruptedException {
        ArrayList<Player> players = game.getPlayers();
        if (currentPlayer == players.size()) {
            currentPlayer = 0;
            if(lastturn){
                this.finalScreen();
                return;
            }
            if(endgame) lastturn=true;
        }

        Player player = players.get(currentPlayer);
        player.getClient().drawPlayingScreen(player, game);
        player.getClient().setTurnFlag(true);
        player.getClient().setPlaceFlag(true);

       if(!lastturn) {
           player.getClient().send("\nIT'S YOUR TURN");
       }
       else {
           player.getClient().send("\nIT'S LAST YOUR TURN");
       }
        for(Player p: players){
            if(p!=player)p.getClient().send("\nIT'S "+ player.getNickname()+ "'s TURN");
        }

        currentPlayer++;

    }

 public boolean checkReadyPlayers(){
    return readyPlayers == game.getPlayers().size();
}

public void checkEndGame(Player player) throws RemoteException, InterruptedException {
        if (player.getPlayerArea().getScore()>=15){ //todo >= 20
            this.endOfTheGame("\n!!!ENDGAME!!!\n" + player.getNickname()+ " has reached 20 points, the game will end next turn");

        }
        if(game.getCommonArea().getResourceDeck().isFinished() && game.getCommonArea().getGoldDeck().isFinished() ){
            this.endOfTheGame("\n!!!ENDGAME!!! \n All decks are empty, the game will end next turn");
        }

}

public void endOfTheGame(String s) throws RemoteException, InterruptedException {
        notifyAll(s, 5);
        endgame = true;

    }

    public void notifyAll(String s, int timeout) throws RemoteException, InterruptedException {
        Iterator<Player> playersIterator = game.getPlayers().iterator();
        while (playersIterator.hasNext()) {
            Player player = playersIterator.next();
            player.getClient().send(s);
            player.getClient().freeze(timeout);
        }
    }

        public void incrementReadyPlayers () {
            readyPlayers += 1;
        }

   public void finalScreen() throws RemoteException, InterruptedException {
       Iterator<Player> playersIterator = game.getPlayers().iterator();
       while (playersIterator.hasNext()) {
           Player player = playersIterator.next();
           player.getClient().freeze(4);
           player.getClient().drawFinalScreen(game);
       }
   }

    public boolean isLastturn() {
        return lastturn;
    }
}

