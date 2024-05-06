package main.java.server.controller;

import main.java.Exceptions.NotPlaceableException;
import main.java.Exceptions.PlayerUndefinedException;
import main.java.server.model.game.Game;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlacementCard;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.remoteInterfaces.GameControllerInterface;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
//todo: midwoork, the code is good

public class GameController extends UnicastRemoteObject implements GameControllerInterface {

    private Game game;

    public GameController(Game game)throws RemoteException {
        this.game = game;
    }
    public void drawCommonCard(String type,int choice, String nickname) throws PlayerUndefinedException {
        switch (type){
            case "Resource":
               game.getPlayerByNickname(nickname).DrawResourceCardFromCommonResource(choice);
            case "Gold":
                game.getPlayerByNickname(nickname).DrawGoldCardFromCommonGold(choice);
        }
    }
    public void drawDeckCard(String type, String nickname) throws RemoteException, PlayerUndefinedException {
        switch (type){
            case "Resource":
                game.getPlayerByNickname(nickname).DrawResourceCardFromResourceDeck();
            case "Gold":
                game.getPlayerByNickname(nickname).DrawGoldCardFromGoldDeck();

        }
    }
    /** The idCard is the number of the card in the hand that the player want to place on his PlayableGrid**/
    public void placeCard(int idCard, String nickname, boolean side, Integer X, Integer Y) throws RemoteException, PlayerUndefinedException, NotPlaceableException {
        PlacementCard placement= new PlacementCard(X, Y);

        Player player = game.getPlayerByNickname(nickname);
        PlayableCard card = player.getHandAsArrayList().get(idCard);

        card.setPlacement(placement);
        card.getPlayingCard().setSide(side);
        if(!player.place(card))
        { throw new NotPlaceableException("This card cannot be placed here");
        }
        player.getClient().setDrawFlag(true);
        player.getClient().setPlaceFlag(false);
        player.getClient().send("CARD PLACED SUCCESFULLY");
        player.getClient().drawPlayingScreen(player, game);
    }

    public void chooseObjective(int idCard, String nickname) throws RemoteException, PlayerUndefinedException {

        Player player = game.getPlayerByNickname(nickname);
        if (idCard ==0)player.getObjectiveCards().remove(1);
        if (idCard ==1)player.getObjectiveCards().remove(0);



        player.getClient().send("OBJECTIVE CHOSEN SUCCESFULLY");
        player.getClient().drawPlayingScreen(player, game);
    }

    public synchronized void drawStartingHand(String nickname) throws RemoteException, PlayerUndefinedException{
        Player player = game.getPlayerByNickname(nickname);
            player.DrawResourceCardFromResourceDeck();
            player.DrawResourceCardFromResourceDeck();
            player.DrawGoldCardFromGoldDeck();
        player.getClient().drawPlayingScreen(player, game);
        //gamenotifier readyplayers++
        //if(Gamenotifier.checkreadyplayers) gamenotifier.turn

    }

    public void  placeStarterCard(int idCard, String nickname, boolean side) throws RemoteException, PlayerUndefinedException, NotPlaceableException {

        Player player = game.getPlayerByNickname(nickname);
        PlayableCard card = player.getHandAsArrayList().get(idCard);
        card.getPlayingCard().setSide(side);
        player.getPlayerArea().placeStarterCard(card);
        player.getHandAsArrayList().remove(card);

        player.getClient().send(" STARTER CARD PLACED SUCCESFULLY");

    }

    //todo add method for startercard


}


