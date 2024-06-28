package main.java.server.model.cardOld;
public class Card {
    protected int id;
    public int getId() {
        return this.id;
    }
    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Card{" +
                ", id=" + id +
                '}';
    }
}
