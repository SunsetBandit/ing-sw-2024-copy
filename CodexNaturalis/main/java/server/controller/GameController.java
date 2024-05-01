package main.java.server.controller;

import main.java.server.model.game.Game;
import main.java.server.remoteInterfaces.GameControllerInterface;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;


public class GameController extends UnicastRemoteObject implements GameControllerInterface {

    private Game game;
    private int playerId;

    public GameController(Game game, int playerId)throws RemoteException {
        this.game = game;
    }
    public void drawCommonCard(String type,int choice){
        switch (type){
            case "Resource":
               game.getPlayers().get(playerId).DrawResourceCardFromCommonResource(choice);
            case "Gold":
                game.getPlayers().get(playerId).DrawGoldCardFromCommonGold(choice);
        }
    }
    public void drawDeckCard(String type)throws RemoteException{
        switch (type){
            case "Resource":
                game.getPlayers().get(playerId).DrawResourceCardFromResourceDeck();
            case "Gold":
                game.getPlayers().get(playerId).DrawGoldCardFromGoldDeck();

        }
    }
    /** The idCard is the number of the card in the hand that the player want to place on his PlayableGrid**/
    public void placeCard(int idCArd)throws RemoteException{
        if(game.getPlayers().get(playerId).place(game.getPlayers().get(playerId).getHandAsArrayList().get(idCArd)))
        {
            System.out.println("The card placed successfully");
        }
        else
        {
            System.out.println("The card could not be placed,try again");
        }

    }

}


/*

 /** Draw a card from a specific deck:
public ResourceCard drawCardFromResourceDeck() {
    return resourceDeck.draw();
}
public GoldCard drawFromCardGoldDeck() {
    return goldDeck.draw();
}
public ObjectiveCard drawFromObjectiveDeck() {
    return objectiveDeck.draw();
}
public StarterCard drawFromStarterDeck() {
    return starterDeck.draw();
}


/** Draw a specific common card:
public ResourceCard drawCommonResourceCard(Integer index) {
    ResourceCard card = commonResourceCards.get(index);
    this.addResourceCardToCommonResourceCards(resourceDeck.draw());
    return card;
}
public GoldCard drawCommonGoldCard(Integer index) {
    GoldCard card = commonGoldCards.get(index);
    this.addGoldCardToCommonGoldCards(goldDeck.draw());
    return card;
}
 */