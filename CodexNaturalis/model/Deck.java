package model;
import model.card.*;
import java.util.ArrayList;

public class Deck {

    protected ArrayList<Card> cards;

    public ArrayList<Card> getCards() {
        return cards;
    }

    public void setCards(ArrayList<Card> cards) {
        this.cards = cards;
    }
}