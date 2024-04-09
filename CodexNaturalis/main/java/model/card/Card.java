package main.java.model.card;
public class Card {
    protected int points;
    protected int id;

    public int getPoints() {
        return this.points;
    }

    public int getId() {
        return this.id;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Card{" +
                "points=" + points +
                ", id=" + id +
                '}';
    }
}
