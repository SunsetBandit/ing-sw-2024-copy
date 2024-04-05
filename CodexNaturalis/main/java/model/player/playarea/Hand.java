package main.java.model.player.playarea;

import main.java.model.card.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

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
    public boolean getCard(T card){
        return this.cards.remove(card);
    }
    public List<T> getCards() {
        return Collections.unmodifiableList(new ArrayList<>(cards));
    }
}
