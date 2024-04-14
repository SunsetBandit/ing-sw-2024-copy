package main.java.model.game.managecards;

import java.util.ArrayList;
import java.util.Collections;

public abstract class Deck<T> {
    ArrayList<T> cards;
    Integer indexOfTheHeadCard = 0;

    public ArrayList<T> getCards() {
        return cards;
    }

    public void setCards(ArrayList<T> cards) {
        this.cards = cards;
    }

    public Integer getIndexOfTheHeadCard() {
        return indexOfTheHeadCard;
    }

    public void setIndexOfTheHeadCard(Integer indexOfTheHeadCard) {
        this.indexOfTheHeadCard = indexOfTheHeadCard;
    }
    public void shuffle(){
        Collections.shuffle(cards);
        indexOfTheHeadCard=0;
    }
    public abstract T draw();
    protected T draw(int index){
        return cards.get(index);
    }
    public boolean isEmpty(){
        return cards.isEmpty();
    }
    public Integer getSizeOfTheDeck(){
        return this.cards.size();
    }
    public Integer getNumOfCardsInTheDeck(){
        return this.cards.size() - indexOfTheHeadCard;
    }
}
