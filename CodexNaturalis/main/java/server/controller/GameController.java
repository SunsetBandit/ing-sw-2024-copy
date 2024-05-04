package main.java.server.controller;

import main.java.Exceptions.NotPlaceableException;
import main.java.Exceptions.PlayerUndefinedException;
import main.java.server.model.game.Game;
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
    public void placeCard(int idCArd, String nickname) throws RemoteException, PlayerUndefinedException, NotPlaceableException {
        if(!game.getPlayerByNickname(nickname).place(game.getPlayerByNickname(nickname).getHandAsArrayList().get(idCArd)))
        { throw new NotPlaceableException("This card cannot be placed here");
        }
        else
        {
            System.out.println("The card could not be placed,try again");
        }

    }

}


