package main.java.model.player;

import main.java.model.card.Card;
import main.java.model.card.PlayingCard;

import java.util.*;

public class Hand<T> {

    /**
     * The hand of card of the player.
     */
    private ArrayList<T> cards;
    private final Integer maximumNumOfCards;

    Hand(Integer maximumNumOfCards){
        this.maximumNumOfCards = maximumNumOfCards;
        cards = new ArrayList<T>();
    }
    public boolean putCard(T card){
        if(this.cards.toArray().length<this.maximumNumOfCards) {
            this.cards.add(card);
            return true;
        }
        return false;
    }
    public boolean dropCard(T card){
        return this.cards.remove(card);
    }
    public Iterator<T> getCards() {
        return (Iterator<T>) Collections.unmodifiableList(new ArrayList<>(cards)).iterator();
    }

    public boolean isEmpty(){ return cards.isEmpty();}

    public static void main(String[] args) {
        Hand<PlayingCard> hand = new Hand<>(3);
        int i = 0;
        while(hand.putCard(new PlayingCard())){
            System.out.println(++i);
        }
    }
}
