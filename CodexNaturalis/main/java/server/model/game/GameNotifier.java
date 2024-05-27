package main.java.server.model.game;

import com.beust.ah.A;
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
    boolean maingame= false;
    boolean finalScreen = false;

    public GameNotifier(Game game) {
        this.game = game;
    }

    public boolean isEndgame() {
        return endgame;
    }
    public boolean isLastTurn(){
        return lastturn;
    }
    public boolean isFinalScreen() {return finalScreen;}
    void StartOfTheGame() throws RemoteException, InterruptedException {
        Iterator<Player> playersIterator = game.getPlayers().iterator();
        notifyAll("\nTHE GAME IS STARTING", 1);
        notifyAll("press Enter to play", 0);
        while (playersIterator.hasNext()) {
            Player player = playersIterator.next();
            player.setGameState(Player.GameState.OBJECTIVE);
            if(player.getColor()==null)player.setColor(game.getAvailableColors().getFirst());
        }
    }

    public  void Turn() throws InterruptedException {
        try {
            System.out.println("turno"+ System.currentTimeMillis());
            ArrayList<Player> players = game.getPlayers();
            if (currentPlayer == players.size()) {
                currentPlayer = 0;
                if (lastturn) {
                    this.finalScreen();
                    return;
                }
                if (endgame) lastturn = true;
            }
            //aggiungere controlli per giocatori crashati e condizioni

            Player player = players.get(currentPlayer);
            //if current player is crashed skips turn.
            if (player.getGameState()== Player.GameState.ENDED)return;



            if (player.isCrashed()) {
                currentPlayer++;
                if (checkCrashedPlayers(player, true)) return;
                Thread.sleep(2000);
                this.Turn();
                return;
            }

            if (checkCrashedPlayers(player, false)) return;


            player.getClient().drawPlayingScreen(player, game);
            if (player.getHandAsArrayList().size() < 3){
                player.getClient().setDrawFlag(true);
            }
            player.getClient().setTurnFlag(true);
            player.getClient().setPlaceFlag(true);
            player.setGameState(Player.GameState.MIDTURN);

            if (!lastturn) {
                player.getClient().send("\nIT'S YOUR TURN");
            } else {
                player.getClient().send("\nIT'S LAST YOUR TURN");
            }
            for (Player p : players) {
                if (p != player) p.getClient().send("\nIT'S " + player.getNickname() + "'s TURN");
            }
            currentPlayer++;
        }catch( Exception e){
            System.out.println(e.getMessage());
            e.printStackTrace();
            Turn();
        }

    }

private  boolean checkCrashedPlayers(Player p, boolean crashed ) throws RemoteException, InterruptedException {
    ArrayList<Player> players = game.getPlayers();
    int crashedPlayers = 0;
    for (Player player : players) {
        if(player.isCrashed())crashedPlayers++;
    }
    if (crashedPlayers < players.size()-1 || crashedPlayers==0) return false;

    else if((crashedPlayers == players.size()-1 && !crashed)){
        p.getClient().send("\nYOU ARE THE LAST PLAYER CONNECTED, YOU WILL BE DECLARED WINNER IN A MINUTE");
        long startTime = System.currentTimeMillis();

        while(System.currentTimeMillis() - startTime < 10000){//todo 600000
             crashedPlayers = 0;
            ArrayList<Player> pp = game.getPlayers();
            for (Player player : pp) {
                if(player.isCrashed())crashedPlayers++;
            }
            if (crashedPlayers != pp.size()-1 || crashedPlayers==0){
                p.getClient().send("\nTutto risolto");
                return false;
            }
            Thread.sleep(2000);
        }
        this.finalScreen();
        p.getClient().send("\nYOU WON a tavolino");
        return true;

    }else if (crashedPlayers==players.size()){
        System.out.println("tutti i giocatori sono disconnessi, fra 15 chiudo il gioco"+ System.currentTimeMillis());

        long startTime = System.currentTimeMillis();
        while(System.currentTimeMillis() - startTime < 15000){

            crashedPlayers = 0;
            ArrayList<Player> pp = game.getPlayers();
            for (Player player : pp) {
                if(player.isCrashed())crashedPlayers++;
            }
            if (crashedPlayers != pp.size() || crashedPlayers==0){
                return false;
            }
            Thread.sleep(2000);
        }
        this.finalScreen();
        return true;

    }
    return false;
}


public int numberOfCrashedPlayers(){
    ArrayList<Player> players = game.getPlayers();
    int crashedPlayers = 0;
    for (Player player : players) {
        if(player.isCrashed())crashedPlayers++;
    }
    return crashedPlayers;
}

 public boolean checkReadyPlayers(){
    return
            (readyPlayers > 0 && readyPlayers + numberOfCrashedPlayers()>= game.getPlayers().size());
}

public void checkEndGame(Player player) throws RemoteException, InterruptedException {
        if (player.getPlayerArea().getScore()>=1){ //todo >= 20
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

   public void finalScreen()  {
        finalScreen = true;
       System.out.println("chiudo il gioco"+ System.currentTimeMillis());
       ArrayList<Player> players = game.getPlayers();
       for (Player player: players) {
           try{
               player.getClient().freeze(4);
               player.getClient().drawFinalScreen(game);
               //todo cancellare i giocatori, il gioco ed eventualmente tornare a lobby
           }catch(RemoteException| InterruptedException e){
               e.printStackTrace();
           }catch(Exception e){
           e.printStackTrace();
            }
       }
       for (Player player: players){
           player.setGameState(Player.GameState.ENDED);
       }
   }

    public boolean isLastturn() {
        return lastturn;
    }

    public boolean isMaingame() {
        return maingame;
    }

    public void setMaingame(boolean maingame) {
        this.maingame = maingame;
    }
}

