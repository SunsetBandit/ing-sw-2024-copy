import card.*;
import java.util.ArrayList;

public class PlayerArea {

    private Card[][] field;

    private map<Item,Integer> counter;

    public Card[][] getField() {
        return field;
    }

    public map<Item, Integer> getCounter() {
        return counter;
    }

    public void setField(Card[][] field) {
        this.field = field;
    }
}
