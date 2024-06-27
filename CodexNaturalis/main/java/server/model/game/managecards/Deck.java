package main.java.server.model.game.managecards;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import main.java.Exceptions.DeckIsFinishedException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;

/**
 * The class deck represent a collection of cards
 * */

public abstract class Deck<T> implements Serializable {
    /**
     * The list of the cards
     * */
    ArrayList<T> cards;
    /**
     * The index of the card
     * */
    Integer indexOfTheHeadCard = 0;
    /**
     * Shuffles the deck
     * */
    public void shuffle(){
        Collections.shuffle(cards);
        indexOfTheHeadCard=0;
    }

    /**
     * Draws the card from the deck at a certain index
     * @throws DeckIsFinishedException The deck is empty
     * */
    public abstract T draw() throws DeckIsFinishedException;

    public T draw(int index){
        return cards.get(index);
    }

    /**
     * Checks if the deck is empty
     * */
    public boolean isEmpty(){
        return cards.isEmpty();
    }

    /**
     * Checks if you have drawn all the cards from a deck, since drawing doesn't remove cards but shifts
     * card index, this is necessary in addition to the method is empty
     * */
    public boolean isFinished(){
        return indexOfTheHeadCard>=cards.size();
    }

    /**
     * Getters and setters.
     * */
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

