package model;
import model.card.*;
import java.util.ArrayList;

public class CommonArea {

    private Deck goldDeck;

    private Deck objectiveDeck;

    private Deck commonCards;

    private Deck resourceDeck;

    private ArrayList<Card> commonObjective;

    public void setResourceDeck(Deck resourceDeck) {
        this.resourceDeck = resourceDeck;
    }

    public void setCommonCards(Deck commonCards) {
        this.commonCards = commonCards;
    }

    public void setObjectiveDeck(Deck objectiveDeck) {
        this.objectiveDeck = objectiveDeck;
    }

    public void setGoldDeck(Deck goldDeck) {
        this.goldDeck = goldDeck;
    }

    public ArrayList<Card> getCommonObjective() {
        return commonObjective;
    }

    public void setCommonObjective(ArrayList<Card> commonObjective) {
        this.commonObjective = commonObjective;
    }

    public Deck getResourceDeck() {
        return resourceDeck;
    }

    public Deck getCommonCards() {
        return commonCards;
    }

    public Deck getObjectiveDeck() {
        return objectiveDeck;
    }

    public Deck getGoldDeck() {
        return goldDeck;
    }
}