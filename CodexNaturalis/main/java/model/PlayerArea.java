package main.java.model;
import main.java.model.card.*;
import java.util.Map;

public class PlayerArea {

    private PlayingCard[][] field;

    private Map<Item,Integer> counter;

    public PlayingCard[][] getField() {
        return field;
    }

    public Map<Item, Integer> getCounter() {
        return counter;
    }

    public void setField(PlayingCard[][] field) {
        this.field = field;
    }

    public PlayerArea(){

    }
}
