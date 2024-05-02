package main.java.server.model.game.managecards;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;

public abstract class Deck<T> implements Serializable {
    ArrayList<T> cards;
    Integer indexOfTheHeadCard = 0;

    /** Shuffles the deck */
    public void shuffle(){
        Collections.shuffle(cards);
        indexOfTheHeadCard=0;
    }

    /** Draws the card from the deck at a certain index */
    public abstract T draw();
    public T draw(int index){
        return cards.get(index);
    }

    /** Checks if the deck is empty*/
    public boolean isEmpty(){
        return cards.isEmpty();
    }

    /** Getters and setters.*/
    public Integer getIndexOfTheHeadCard() {
        return indexOfTheHeadCard;
    }
    public ArrayList<T> getCards() {
        return cards;
    }
    public void setCards(ArrayList<T> cards) {
        this.cards = cards;
    }
    public void setIndexOfTheHeadCard(Integer indexOfTheHeadCard) {
        this.indexOfTheHeadCard = indexOfTheHeadCard;
    }
    public Integer getSizeOfTheDeck(){
        return this.cards.size();
    }
    public Integer getNumOfCardsInTheDeck(){
        return this.cards.size() - indexOfTheHeadCard;
    }
}
