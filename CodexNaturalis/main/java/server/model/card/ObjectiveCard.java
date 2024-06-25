package main.java.server.model.card;

import java.io.Serializable;

/**
 * The class ObjectiveCard is the specific type objective of the cards
 * */

public class ObjectiveCard extends Card implements Serializable {
    /**
     * The points that u can gain from the achievement of the goal
     * */
    private int points;
    /**
     * The type of Objectivecard
     * */
    private Objective objective;

    /**
     * Generic constructor
     * */
    public ObjectiveCard() {
    }
    /**
     * The Constructor of ObjectiveCard:
     * @param id the id of the card
     * @param points the points u can gain from the achievement of the goal
     * @param objective the type of the ObjectiveCard
     * */

    public ObjectiveCard(int id, int points, Objective objective) {
        super(id);
        this.points = points;
        this.objective = objective;
    }

    /**
     * Getters and setters.
     * */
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
