package main.java.server.model.card;

import java.io.Serializable;

public class ObjectiveCard extends Card implements Serializable {
    private int points;
    private Objective objective;

    public ObjectiveCard() {
    }

    public ObjectiveCard(int id, int points, Objective objective) {
        super(id);
        this.points = points;
        this.objective = objective;
    }

    /** Getters and setters.*/
    public Objective getObjective() {
        return objective;
    }

    public void setObjective(Objective objective) {
        this.objective = objective;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    @Override
    public String toString() {
        return "ObjectiveCard{" +
                "points=" + points +
                ", objective=" + objective +
                "} " + super.toString();
    }
}
