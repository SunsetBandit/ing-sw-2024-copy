package main.java.model.card;
public class ObjectiveCard extends Card{
    private Objective objective;
    private Item item;

    public Objective getObjective() {
        return objective;
    }

    public Item getItem() {
        return item;
    }

    public void setObjective(Objective objective) {
        this.objective = objective;
    }

    public void setItem(Item item) {
        this.item = item;
    }
}
