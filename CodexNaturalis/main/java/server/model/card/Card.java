package main.java.server.model.card;

import java.io.Serializable;

public class Card implements Serializable {
    private int id;



    public Card() {
    }

    public Card(int id) {
        this.id = id;
    }

    /** Getters and setters */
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
}

