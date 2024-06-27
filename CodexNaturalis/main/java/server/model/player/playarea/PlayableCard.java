
package main.java.server.model.player.playarea;

import main.java.server.model.card.PlayingCard;

import java.io.Serializable;

/**
 * The class playable card contains all the stuff that a card must have to be playable
 * */

public class PlayableCard implements Serializable {
    /**
     * The effective card
     * */
    public PlayingCard card;
    /**
     * The placement of the card
     * */
    public PlacementCard placement;
    /**
     * A boolean to check the objective*/
    public boolean objectiveChecked;
    /**
     * The order of placing of the card
     * */
    public int orderOfPlacing=0;

    /**
     * Generic constructor
     * */
    public PlayableCard() {
    }

    public PlayableCard(PlayingCard cardToMakePlayable) {
        card = cardToMakePlayable;
    }

    /**
     * This object associates a card to its placement in the playable grid.
     * @param cardToMakePlayable the PlayingCard to position
     * @param placementOfTheCard where the card is placed
     */
    public PlayableCard(PlayingCard cardToMakePlayable, PlacementCard placementOfTheCard) {
        card = cardToMakePlayable;
        placement = placementOfTheCard;
    }

    /**
     * Getters and setters:
     */

    public PlayingCard getPlayingCard() {
        return card;
    }

    public PlacementCard getPlacement() {
        return placement;
    }

    public void setCard(PlayingCard card) {
        this.card = card;
    }

    public void setPlacement(PlacementCard placement) {
        this.placement = placement;
    }

    public boolean isObjectiveChecked() {
        return objectiveChecked;
    }

    public void setObjectiveChecked(boolean objectiveChecked) {
        this.objectiveChecked = objectiveChecked;
    }

    @Override
    public String toString() {
        return "PlayableCard{" +
                "card=" + card +
                ", placement=" + placement +
                ", objectiveChecked=" + objectiveChecked +
                '}';
    }

    public int getOrderOfPlacing() {
        return orderOfPlacing;
    }

    public void setOrderOfPlacing(int orderOfPlacing) {
        this.orderOfPlacing = orderOfPlacing;
    }

}
