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


    public PlayableCard(){}

    public PlayableCard(PlayingCard cardToMakePlayable){
        card = cardToMakePlayable;
    }

    public PlayableCard(PlayingCard cardToMakePlayable, PlacementCard placementOfTheCard){
        card = cardToMakePlayable;
        placement = placementOfTheCard;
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

    public FaceCard getFace() {
        return face;
    }

    public PlayingCard getCardFaceDown() {
        return cardFaceDown;
    }

    public PlayingCard getCard() {
        return card;
    }

    public PlacementCard getPlacement() {
        return placement;
    }

    public void setCard(PlayingCard card) {
        this.card = card;
    }

    public void setCardFaceDown(PlayingCard cardFaceDown) {
        this.cardFaceDown = cardFaceDown;
    }

    public void setFace(FaceCard face) {
        this.face = face;
    }

    public void setPlacement(PlacementCard placement) {
        this.placement = placement;
    }

    public PlayingCard getCardToPlace(){
        if(face != null){
            if(face == FaceCard.FACEUP)
                return card;
            else
                return cardFaceDown;
        }
        return null;
    }
    @Override
    public String toString() {
        return "PlayableCard{" +
                "card=" + card +
                ", cardFaceDown=" + cardFaceDown +
                ", face=" + face +
                ", placement=" + placement +
                '}';
    }
}
