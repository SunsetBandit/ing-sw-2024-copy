package main.java.server.model.cardOld;

public class  ObjectiveCard extends Card{
    private Objective objective;
    protected int points;
    private Item item;

    public Objective getObjective() {
        return objective;
    }

    public Item getItem() {
        return item;
    }

    public int getPoints() {
        return points;
    }

    public void setObjective(Objective objective) {
        this.objective = objective;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public void setPoints(int points) {
        this.points = points;
    }
}
