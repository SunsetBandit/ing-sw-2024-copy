package main.java.server.controller.RMI;

import main.java.Exceptions.DeckIsFinishedException;
import main.java.Exceptions.GoldCostException;
import main.java.Exceptions.NotPlaceableException;
import main.java.Exceptions.PlayerUndefinedException;
import main.java.server.model.game.Game;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlacementCard;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.remoteInterfaces.GameControllerInterface;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class GameController extends UnicastRemoteObject implements Serializable, GameControllerInterface {

    private Game game;

    public GameController(Game game)throws RemoteException {
        this.game = game;
    }
    public void drawCommonCard(String type,int choice, String nickname) throws RemoteException, PlayerUndefinedException, InterruptedException {
        Player player = game.getPlayerByNickname(nickname);
        switch (type.toLowerCase()){
            case "resource":
               player.DrawResourceCardFromCommonResource(choice);
               break;
            case "gold":
                player.DrawGoldCardFromCommonGold(choice);
                break;
        }
        player.getClient().setDrawFlag(false);
        player.getClient().drawCommonArea(game,player);

        if(!player.getClient().isPlaceFlag()) {
            if(player.getClient()!=null){
                player.getClient().setTurnFlag(false);
                player.getClient().send("YOU HAVE DRAWN. END OF YOUR TURN");
                game.getGameNotifier().checkEndGame(player);
                player.setGameState(Player.GameState.MAINGAME);
                game.getGameNotifier().Turn();
            }else{
                //todo tcp
            }

        }
    }
    public void drawDeckCard(String type, String nickname) throws RemoteException, PlayerUndefinedException, InterruptedException, DeckIsFinishedException {
        Player player = game.getPlayerByNickname(nickname);
        switch (type.toLowerCase()){
            case "resource":
                player.DrawResourceCardFromResourceDeck();
                break;
            case "gold":
                player.DrawGoldCardFromGoldDeck();
                break;
        }

        if(player.getClient()!=null){
            player.getClient().setDrawFlag(false);
            player.getClient().drawCommonArea(game,player);

            if(!player.getClient().isPlaceFlag()) {
                player.getClient().setTurnFlag(false);
                player.getClient().send("YOU HAVE DRAWN. END OF YOUR TURN");
                game.getGameNotifier().checkEndGame(player);
                player.setGameState(Player.GameState.MAINGAME);
                game.getGameNotifier().Turn();

            }

        }else{
            //todo tcp
        }


    }

    /** The idCard is the number of the card in the hand that the player want to place on his PlayableGrid**/
    public void placeCard(int idCard, String nickname, boolean side, Integer X, Integer Y) throws RemoteException, PlayerUndefinedException, NotPlaceableException, GoldCostException, InterruptedException {

        PlacementCard placement = new PlacementCard(X, Y);

           Player player = game.getPlayerByNickname(nickname);
           PlayableCard card = player.getHandAsArrayList().get(idCard);

           card.setPlacement(placement);
           card.getPlayingCard().setSide(side);
           if (!player.place(card)) {
               throw new NotPlaceableException("This card cannot be placed here");
               //this exception will, in fact, never be thrown because player.place throws more specific exeptions after update
           }
           player.setPlacedcards(player.getPlacedcards()+1);
           card.setOrderOfPlacing(player.getPlacedcards());

           if(player.getClient()!=null){
               player.getClient().drawPlayingScreen(player, game);
           }else{
               //todo tcp
           }

           if(!game.getGameNotifier().isLastturn())
           {
            if(player.getClient()!=null){
                player.getClient().setDrawFlag(true);
                player.getClient().setPlaceFlag(false);
                player.getClient().send("CARD PLACED SUCCESFULLY");
            }else{
                //todo tcp
            }
           } else {
              if(player.getClient()!=null){
                  player.getClient().setPlaceFlag(false);
                  player.getClient().setTurnFlag(false);
                  player.getClient().send("CARD PLACED SUCCESFULLY, THIS WAS YOUR LAST TURN. WAIT FOR THE OTHER PLAYERS");
              }else{
                  //todo tcp
              }
               addObjectivesPoints(player);
               player.setGameState(Player.GameState.ENDED);
               game.getGameNotifier().Turn();

           }
    }

    public void chooseObjective(int idCard, String nickname) throws RemoteException, PlayerUndefinedException {

        Player player = game.getPlayerByNickname(nickname);
        if (idCard ==0)player.getObjectiveCards().remove(1);
        if (idCard ==1)player.getObjectiveCards().remove(0);


        if (player.getClient()!=null){
            player.getClient().send("OBJECTIVE CHOSEN SUCCESFULLY");
            player.getClient().drawPlayingScreen(player, game);
        }else{
            //todo tcp send and draw
        }
        player.setGameState(Player.GameState.STARTERCARD);

    }

    public synchronized void drawStartingHand(String nickname) throws RemoteException, PlayerUndefinedException, InterruptedException, DeckIsFinishedException {
        Player player = game.getPlayerByNickname(nickname);
            player.DrawResourceCardFromResourceDeck();
            player.DrawResourceCardFromResourceDeck();
            player.DrawGoldCardFromGoldDeck();
       // player.getClient().drawPlayingScreen(player, game);
        game.getGameNotifier().incrementReadyPlayers();
        if(player.getClient()!=null){
            player.getClient().drawPlayingScreen(player, game);
            player.getClient().setDrawFlag(false);
            player.getClient().send("STARTER CARD PLACED SUCCESFULLY");
            player.getClient().send("Waiting for the other players...");
        }else{
            //todo stessa roba ma tcp
        }

        if(game.getGameNotifier().checkReadyPlayers() && !game.getGameNotifier().isMaingame()){
            game.getGameNotifier().setMaingame(true);
            game.getGameNotifier().Turn();

        }

    }

    public void  placeStarterCard(int idCard, String nickname, boolean side) throws RemoteException, PlayerUndefinedException, NotPlaceableException {

        Player player = game.getPlayerByNickname(nickname);
        PlayableCard card = player.getHandAsArrayList().get(idCard);
        card.getPlayingCard().setSide(side);
        player.getPlayerArea().placeStarterCard(card);
        player.getHandAsArrayList().remove(card);

        if(player.getClient()!=null){
            player.getClient().send("STARTER CARD PLACED SUCCESFULLY");
        }else{
            //todo messaggio tcp
        }
        player.setGameState(Player.GameState.MAINGAME);


    }

    private void addObjectivesPoints(Player player) throws RemoteException {
        int points=0;
        points += player.verifyObjectiveCard(player.getSecretObjective());
        points +=  player.verifyObjectiveCard(player.getCommonArea().getCommonObjectiveCardsAsList().get(0));
        points += player.verifyObjectiveCard(player.getCommonArea().getCommonObjectiveCardsAsList().get(1));

        if(player.getClient()!=null){
            player.getClient().send("You got "+ points +" points from objective cards");
        }else{
            //todo tcp
        }

    }

    public void flipCard(String nickname, int cardId) throws RemoteException, PlayerUndefinedException {
        Player player = game.getPlayerByNickname(nickname);
        for (PlayableCard c:  player.getHandAsArrayList()) {
            if (c.getPlayingCard().getId() == cardId) c.getPlayingCard().setSide(!c.getPlayingCard().isSide());
        }
    }

}


