package main.java.server.model.player.playarea;

import main.java.Exceptions.GoldCostException;
import main.java.server.model.card.ObjectiveCard;


import java.io.Serializable;
import java.util.Objects;

public class PlayerArea implements Serializable {
    private PlayableGrid gridOfCards;
    private final Verifier verifier;
    private Integer score;

    public PlayerArea(Integer maximumWidthOfTheGrid, Integer maximumHeightOfTheGrid) {
        gridOfCards = new PlayableGrid(maximumWidthOfTheGrid, maximumHeightOfTheGrid);
        verifier = new Verifier();
        score = 0;
    }

    /**
     * @param starterCard The StarterCard to place at the beginning of a game.
     * @throws RuntimeException Throws if the StarterCard is placed yet.
     */
    public void placeStarterCard(PlayableCard starterCard) throws RuntimeException {
        /*
         * halfX and halfY are defined in 2 ways because the values of the grid
         * might be even or odd. And with the natural casting by division in int
         * we lose an increment.
         * */
        int halfX = gridOfCards.getWidth() % 2 == 0 ? (gridOfCards.getWidth() / 2) - 1 : (gridOfCards.getWidth() / 2);
        int halfY = gridOfCards.getHeight() % 2 == 0 ? (gridOfCards.getHeight() / 2) - 1 : (gridOfCards.getHeight() / 2);
        //if (gridOfCards.getOrigin() != null)
           // throw new RuntimeException("StarterCard is already placed.");
        starterCard.setPlacement(new PlacementCard(halfX, halfY));
        gridOfCards.setOrigin(starterCard);
    }

    /**
     * @param cardToPlace The card to place.
     * @throws RuntimeException Throws if a PlayingCard is placed yet in the placement defined.
     */
    public void placeCard(PlayableCard cardToPlace) throws RuntimeException, GoldCostException {
        PlacementCard starter = new PlacementCard(0,0);

            if (gridOfCards.getCard(cardToPlace.getPlacement()) != null || Objects.equals(cardToPlace.getPlacement(), starter))
                throw new RuntimeException("A card is already placed here.");
            if (verifier.isEnableToPlaceACard(gridOfCards, cardToPlace)) {
                gridOfCards.putCard(cardToPlace);
                if (!cardToPlace.getPlayingCard().isSide())
                    score += gridOfCards.collectPointsOfACard(cardToPlace.getPlayingCard());
            } else {throw new RuntimeException("You can't place a card in this position");}
    }

    /** Getters and setters: */
    public Integer getScore() {
        return score;
    }
    public void setScore(int score){
        this.score = score;
    }
    public PlayableGrid getGridOfCards() {
        return gridOfCards;
    }

    public void setGridOfCards(PlayableGrid pg){
        this.gridOfCards = pg;
    }

    /** Updates the score, given an objective card.*/
    public int verifyObjectiveCard(ObjectiveCard card) {
        score += gridOfCards.collectPointsOfAObjectiveCard(card);
        return gridOfCards.collectPointsOfAObjectiveCard(card);
    }

}
