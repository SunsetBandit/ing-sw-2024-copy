package main.java.server.model.card;

import java.io.Serializable;

/**
 * The Class card is the superclass of the other cards. The type of the card can be: Gold,Objective,Resource and Starter
 * */

public class Card implements Serializable, Cloneable{

    /**
     * The id identify the card
     * */
    private int id;

    /**
     * Generic constructor
     * */
    public Card() {
    }
    /**
     * The Constructor of the card:
     * @param id the id of the card
     * */
    public Card(int id) {
        this.id = id;
    }

    /**
     * Getters and setters
     * */
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Card{" +
                "id=" + id +
                '}';
    }

    @Override
    public Object clone() {
        try {
            return (Card) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}

