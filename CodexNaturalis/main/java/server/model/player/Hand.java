package main.java.server.model.player;

import main.java.server.model.cardOld.PlayingCard;
import main.java.server.model.player.playarea.PlayableCard;

import java.io.Serializable;
import java.util.*;

/**
 * The public class Hand represents the hand of a player and the card inside it
 * */

public class Hand<T> implements Serializable {
    /**
     * List of the cards in the hand
     * */
    private ArrayList<T> cards;
    /**
     * Max number of cards
     * */
    private final Integer maximumNumOfCards;

    /**
     * The hand of the player.
     * Constructor:
     * @param maximumNumOfCards Max number of cards
     * */

    public Hand(Integer maximumNumOfCards) {
        this.maximumNumOfCards = maximumNumOfCards;
        cards = new ArrayList<>();
    }

    /**
     * Adds a card to the hand.
     * @param card the card to add
     * @return true if the action went good, false if not
     * */
    public boolean putCard(T card) {
        if (cards.toArray().length < maximumNumOfCards) {
            cards.add(card);
            return true;
        }
        return false;
    }

    public void setCards(ArrayList<T> cards){
        this.cards = cards;
    }

    /** Removes a card from the hand.*/
    public void dropCard(T card) {
        cards.remove(card);
    }

    /** Returns an iterator with the cards in the hand.*/
    public Iterator<T> getCards() {
        return cards.iterator();
    }

    /** Returns an ArrayList with the cards in the hand.*/
    public ArrayList<T> getCardsAsList() {
        return cards;
    }


    /** Checks if the hand is empty.*/
    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public static void main(String[] args) {
        Hand<PlayingCard> hand = new Hand<>(3);
        int i = 0;
        while (hand.putCard(new PlayingCard())) {
            System.out.println(++i);
        }
    }
}
