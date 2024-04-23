package main.controller;

import main.java.model.game.Game;

public class UserInterface {

    private Game game;
    private int playerId;

    public UserInterface(Game game, int playerId) {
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
    public void drawDeckCard(String type){
        switch (type){
            case "Resource":
                game.getPlayers().get(playerId).DrawResourceCardFromResourceDeck();
            case "Gold":
                game.getPlayers().get(playerId).DrawGoldCardFromGoldDeck();

        }
    }
    public void placeCard(){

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