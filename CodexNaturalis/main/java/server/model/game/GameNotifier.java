package main.java.server.model.game;

import com.beust.ah.A;
import main.java.server.model.card.ObjectiveCard;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.SkeletonInterface;

import java.io.*;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class GameNotifier implements Serializable {
    /**
     * The game associated to the game notifier
     * */
    Game game;
    /**
     * Number of the current player*/
    int currentPlayer = 0;
    /**
     * Number of the ready players
     * */
    int readyPlayers = 0;
    /**
     * A boolean to check if we are in the end game
     * */
    boolean endgame = false;
    /**
     * A boolean to check if we are in the last turn
     * */
    boolean lastturn= false;
    /**
     * A boolean to check if we are in the main game
     * */
    boolean maingame= false;
    /**
     * A boolean to check if we are in the final screen
     * */
    boolean finalScreen = false;

    /**
     * Constructor of GameNotifier:
     * @param game the game that will be associated
     * */

    public GameNotifier(Game game) {
        this.game = game;
    }

    /**
     * Boolean method to check if we are in the end game
     * */
    public boolean isEndgame() {
        return endgame;
    }

    /**
     * Boolean method to check if we are in the last turn
     * */
    public boolean isLastTurn(){
        return lastturn;
    }

    /**
     * Boolean method to check if we are in the final screen
     * */
    public boolean isFinalScreen() {return finalScreen;}

    /**
     * A method called to start the game notifying all the thread
     * @throws RemoteException Remote exception
     * @throws InterruptedException  Interrupted exception
     * */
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

    /**
     * Checks if the game is in the end phase and updates all the attributes of the game and
     * updates the attributes of the player who is actually in his turn
     * @throws InterruptedException Interrupted Exception
     * */
    public  void Turn() throws InterruptedException {
        try {
           // System.out.println("turno"+ System.currentTimeMillis());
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

            if(player.getClient()!= null){
                player.getClient().drawPlayingScreen(player, game);
            }
            else /*tcp communication*/{

                ObjectOutputStream out = player.getOut();
                out.writeObject("drawPlayingScreen");
                out.flush();
            }

            if (player.getHandAsArrayList().size() < 3){
                if(player.getClient()!= null){
                    player.getClient().setDrawFlag(true);
                }
                else /*tcp communication*/{
                    ObjectOutputStream out = player.getOut();
                    out.writeObject("setDrawFlag");
                    out.writeObject(true);
                    out.flush();

                }
            }


                if(player.getClient()!= null){
                    player.getClient().setTurnFlag(true);
                    player.getClient().setPlaceFlag(true);
                }
                else /*tcp communication*/{
                    ObjectOutputStream out = player.getOut();
                    out.writeObject("setTurnFlag");
                    out.writeObject(true);
                    out.writeObject("setPlaceFlag");
                    out.writeObject(true);
                    out.flush();

                }


            player.setGameState(Player.GameState.MIDTURN);

            if(player.getClient()!=null){
                if (!lastturn) {
                    player.getClient().send("\nIT'S YOUR TURN");
                } else {
                    player.getClient().send("\nIT'S LAST YOUR TURN");
                }
                for (Player p : players) {
                    if (p != player) p.getClient().send("\nIT'S " + player.getNickname() + "'s TURN");
                }
            }else{
                ObjectOutputStream out = player.getOut();
                if(!lastturn){
                    out.writeObject("send");
                    out.writeObject("\nIT'S YOUR TURN");
                }else{
                    out.writeObject("send");
                    out.writeObject("\nIT'S LAST YOUR TURN");
                }
                for(Player p:players){
                    if(p!= player){
                        ObjectOutputStream out2 = player.getOut();
                        out2.writeObject("send");
                        out2.writeObject("\nIT'S " + player.getNickname() + "'s TURN");
                    }
                }
                out.flush();
            }
            currentPlayer++;
        }catch( Exception e){
            System.out.println(e.getMessage());
            e.printStackTrace();
            Thread.sleep(4000);
            Turn();
        }

    }

    /**
     * A method call to check the crashed players in the game and to manage it. If the player passed is the last one in the game
     * for about 60 seconds, he will win the game.
     * @param crashed the boolean to check if the player is crashed or not
     * @param p the player to check
     * @return true if the game will end, false if the game will restart
     * */
    private  boolean checkCrashedPlayers(Player p, boolean crashed ) throws RemoteException, InterruptedException {
        ArrayList<Player> players = game.getPlayers();
        int crashedPlayers = 0;
        for (Player player : players) {
            if(player.isCrashed())crashedPlayers++;
        }
        if (crashedPlayers < players.size()-1 || crashedPlayers==0) return false;

        else if((crashedPlayers == players.size()-1 && !crashed)){
            if(p.getClient()!=null){
            p.getClient().send("\nYOU ARE THE LAST PLAYER CONNECTED, YOU WILL BE DECLARED WINNER IN A MINUTE");
        }else{
            ObjectOutputStream out = p.getOut();
            try {
                out.writeObject("send");
                out.writeObject("\nYOU ARE THE LAST PLAYER CONNECTED, YOU WILL BE DECLARED WINNER IN A MINUTE");
                out.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }

        }
            long startTime = System.currentTimeMillis();

            while(System.currentTimeMillis() - startTime < 10000){//todo 600000
                 crashedPlayers = 0;
                ArrayList<Player> pp = game.getPlayers();
                for (Player player : pp) {
                    if(player.isCrashed())crashedPlayers++;
                }
                if (crashedPlayers != pp.size()-1 || crashedPlayers==0){
                    if(p.getClient()!=null){
                        p.getClient().send("\nTutto risolto");
                    }else{
                    ObjectOutputStream out = p.getOut();
                    try {
                        out.writeObject("send");
                        out.writeObject("\nTutto risolto");
                        out.flush();
                    } catch (IOException e) {
                       // throw new RuntimeException(e);
                    }
                }return false;
                }
                Thread.sleep(2000);
            }
            this.finalScreen();
            if(p.getClient()!=null){
            p.getClient().send("\nYOU WON a tavolino");
        }else{
            ObjectOutputStream out = p.getOut();
            try {
                out.writeObject("send");
                out.writeObject("\nYOU WON a tavolino");
                out.flush();
            } catch (IOException e) {
               e.printStackTrace();
            }

        }
            return true;

    }else if (crashedPlayers==players.size()){
        System.out.println("tutti i giocatori sono disconnessi, fra 15 secondi chiudo il gioco con id: "+ game.getId());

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

    /**
     * @return the number of crashed players
     * */
    public int numberOfCrashedPlayers(){
        ArrayList<Player> players = game.getPlayers();
        int crashedPlayers = 0;
        for (Player player : players) {
            if(player.isCrashed())crashedPlayers++;
        }
        return crashedPlayers;
    }

    /**
     * Returns a boolean to check if there are ready players
     * */
    public boolean checkReadyPlayers(){
        return
                (readyPlayers > 0 && readyPlayers + numberOfCrashedPlayers()>= game.getPlayers().size());
    }

    /**
     * A method called to check if we are in the End game
     * @param player the player that has reached 20 points
     * @throws RemoteException
     * @throws InterruptedException
     * */
    public void checkEndGame(Player player) throws RemoteException, InterruptedException {
            if (player.getPlayerArea().getScore()>=1){ //todo >= 20
                this.endOfTheGame("\n!!!ENDGAME!!!\n" + player.getNickname()+ " has reached 20 points, the game will end next turn");

            }
            if(game.getCommonArea().getResourceDeck().isFinished() && game.getCommonArea().getGoldDeck().isFinished() ){
                this.endOfTheGame("\n!!!ENDGAME!!! \n All decks are empty, the game will end next turn");
            }

    }

    /**
     * Notifies all the threads that the game is ended
     * @param s the string the game is ended
     * */
    public void endOfTheGame(String s) throws RemoteException, InterruptedException {
            notifyAll(s, 5);
            endgame = true;

        }

    /**
     * Notifies all the players with the message s
     * @param s the message
     * @param timeout the timeout */
    public void notifyAll(String s, int timeout) throws RemoteException, InterruptedException {
        Iterator<Player> playersIterator = game.getPlayers().iterator();
        while (playersIterator.hasNext()) {
            Player player = playersIterator.next();
            if(player.getClient()!=null){
                player.getClient().send(s);
                //player.getClient().freeze(timeout);
            }else{
                ObjectOutputStream out = player.getOut();
                try {
                    out.writeObject("send");
                    out.writeObject(s);
//                    out.writeObject("freeze");
//                    out.writeObject(timeout);
                    out.flush();
                } catch (IOException e) {
                   // throw new RuntimeException(e);
                }


            }
        }
    }

    /**
     * Increments the number of ready players by one
     * */
    public void incrementReadyPlayers () {
            readyPlayers += 1;
    }

    /**
     * Call the final screen
     * */
   public void finalScreen()  {
        finalScreen = true;
       System.out.println("chiudo il gioco"+ System.currentTimeMillis());
       ArrayList<Player> players = game.getPlayers();
       for (Player player: players) {
           try{
               if(player.getClient()!=null){
                  // player.getClient().freeze(4);
                   player.getClient().drawFinalScreen(game);
               }else{
                   ObjectOutputStream out = player.getOut();
//                   out.writeObject("freeze");
//                   out.writeObject(4);

                   out.writeObject("drawFinalScreen");

                   out.flush();

               }
               //todo cancellare i giocatori, il gioco ed eventualmente tornare a lobby
           }catch(RemoteException e){
             //  e.printStackTrace();
           }catch(Exception e){
          // e.printStackTrace();
            }
           finally {
               player.setGameState(Player.GameState.ENDED);
           }
       }
       for (Player player: players){
           player.setGameState(Player.GameState.ENDED);
       }
   }

    /**
     * Return the state of last turn
     * */
    public boolean isLastturn() {
        return lastturn;
    }

    /**
     * Return the state of main game
     * */
    public boolean isMaingame() {
        return maingame;
    }

    /**
     * Set the main game
     * */
    public void setMaingame(boolean maingame) {
        this.maingame = maingame;
    }

}

