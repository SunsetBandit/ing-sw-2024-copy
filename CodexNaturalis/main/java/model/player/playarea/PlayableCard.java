package main.java.model.player.playarea;

import main.java.model.card.PlayingCard;

public class PlayableCard extends PlayingCard{
    /**
     * the face choosed to place in the grid.
     */
    private boolean faceToPlace;
    /**
     * the placement in the grid.
     */
    private PlacementCard placement;

    public PlacementCard getPlacement() {
        return placement;
    }

    public void setFaceToPlace(boolean faceToPlace) {
        this.faceToPlace = faceToPlace;
    }

    public void setPlacement(PlacementCard placement) {
        this.placement = placement;
    }
}
