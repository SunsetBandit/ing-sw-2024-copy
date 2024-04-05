package main.java.model.player.playarea;

import main.java.model.card.PlayingCard;

public class PlayableCard{

    /**
     * The entity card that PlayableCard is associated.
     * Default face of the card is faceup.
     */
    private PlayingCard card;
    /**
     * The facedown of the card.
     */
    private PlayingCard cardFaceDown;
    /**
     * the face choosed to place in the grid.
     */
    private FaceCard face;

    /**
     * the placement in the grid.
     */
    private PlacementCard placement;

    public PlayableCard(PlayingCard cardToMakePlayable){
        card = cardToMakePlayable;
    }

    public PlayableCard(PlayingCard cardToMakePlayable, PlacementCard placementOfTheCard){
        card = cardToMakePlayable;
    }

    public PlayableCard(PlayingCard cardToMakePlayable,
                        PlayingCard cardFaceDownToMakePlayable,
                        FaceCard faceOfTheCard){
        card = cardToMakePlayable;
        cardFaceDown = cardFaceDownToMakePlayable;
        face = faceOfTheCard;
    }

    public PlayableCard(PlayingCard cardToMakePlayable,
                        PlayingCard cardFaceDownToMakePlayable,
                        FaceCard faceOfTheCard, PlacementCard placementOfTheCard){
        card = cardToMakePlayable;
        cardFaceDown = cardFaceDownToMakePlayable;
        face = faceOfTheCard;
        placement = placementOfTheCard;
    }

    public PlacementCard getPlacement() {
        return placement;
    }

    public void setFaceToPlace(FaceCard faceToPlace) {
        face = faceToPlace;
    }

    public void setPlacement(PlacementCard placementToDefine) {
        placement = placementToDefine;
    }
}
