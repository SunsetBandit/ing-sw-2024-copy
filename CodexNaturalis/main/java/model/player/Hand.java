package main.java.model.player;

import main.java.model.cardOld.PlayingCard;

import java.util.*;

public class Hand<T> {

    /**
     * The hand of card of the player.
     */
    private final ArrayList<T> cards;
    private final Integer maximumNumOfCards;

    Hand(Integer maximumNumOfCards) {
        this.maximumNumOfCards = maximumNumOfCards;
        cards = new ArrayList<T>();
    }

    public boolean putCard(T card) {
        if (cards.toArray().length < maximumNumOfCards) {
            cards.add(card);
            return true;
        }
        return false;
    }

    public void dropCard(T card) {
        cards.remove(card);
    }

    public Iterator<T> getCards() {
        return cards.iterator();
    }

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
