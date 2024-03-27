package main.java.model;
import main.java.model.card.*;
import java.util.Map;

public class PlayerArea {

    private Card[][] field;

    private Map<Item,Integer> counter;

    public Card[][] getField() {
        return field;
    }

    public Map<Item, Integer> getCounter() {
        return counter;
    }

    public void setField(Card[][] field) {
        this.field = field;
    }
}
