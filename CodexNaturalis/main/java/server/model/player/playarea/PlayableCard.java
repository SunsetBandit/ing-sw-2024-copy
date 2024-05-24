
package main.java.server.model.player.playarea;

import main.java.server.model.card.PlayingCard;

import java.io.Serializable;

public class PlayableCard implements Serializable {
    public PlayingCard card;
    public PlacementCard placement;
    public boolean objectiveChecked;
    public int orderOfPlacing=0;

    public PlayableCard() {
    }

    public PlayableCard(PlayingCard cardToMakePlayable) {
        card = cardToMakePlayable;
    }

    /**
     * This object associates a card to its placement in the playable grid.
     *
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
