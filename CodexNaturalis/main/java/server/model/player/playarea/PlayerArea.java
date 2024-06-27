package main.java.server.model.player.playarea;

import main.java.Exceptions.GoldCostException;
import main.java.server.model.card.ObjectiveCard;


import java.io.Serializable;
import java.util.Objects;

/**
 * The class PlayableGrid is used to check lot of parameters that we need to score points and to place cards.
 * This class has also the playing field of each player. It's a matrix, using a XY coordinate system.
 * */

public class PlayerArea implements Serializable {
    /**
     * Grid where we are going to place all the cards
     * */
    private PlayableGrid gridOfCards;
    /**
     * A verifier that will verify if the card are placeable on the grid or not with his methods
     * */
    private final Verifier verifier;
    /**
     * The score of the player
     * */
    private Integer score;

    /**
     * Constructor of PlayerArea:
     * @param maximumHeightOfTheGrid Max height of the player area
     * @param maximumWidthOfTheGrid Max width of the player area
     * */

    public PlayerArea(Integer maximumWidthOfTheGrid, Integer maximumHeightOfTheGrid) {
        gridOfCards = new PlayableGrid(maximumWidthOfTheGrid, maximumHeightOfTheGrid);
        verifier = new Verifier();
        score = 0;
    }

    /**
     * Places the starter card.
     * halfX and halfY are defined in 2 ways because the values of the grid
     * might be even or odd. And with the natural casting by division in int
     *  we lose an increment.
     * @param starterCard The StarterCard to place at the beginning of a game.
     * @throws RuntimeException Throws if the StarterCard is placed yet.
     */
    public void placeStarterCard(PlayableCard starterCard) throws RuntimeException {

        int halfX = gridOfCards.getWidth() % 2 == 0 ? (gridOfCards.getWidth() / 2) - 1 : (gridOfCards.getWidth() / 2);

        int halfY = gridOfCards.getHeight() % 2 == 0 ? (gridOfCards.getHeight() / 2) - 1 : (gridOfCards.getHeight() / 2);

        starterCard.setPlacement(new PlacementCard(halfX, halfY));

        gridOfCards.setOrigin(starterCard);
    }

    /**
     * Place a Card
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

    /**
     * Getters and setters:
     * */

    public Integer getScore() {
        return score;
    }
    public void setScore(int score){
        this.score = score;
    }
    public PlayableGrid getGridOfCards() {
        return gridOfCards;
    }

    /**
     * Updates the score, given an objective card.
     * @param card the objective card to check
     * @return the score updated
     * */
    public int verifyObjectiveCard(ObjectiveCard card) {
        score += gridOfCards.collectPointsOfAObjectiveCard(card);
        return gridOfCards.collectPointsOfAObjectiveCard(card);
    }

    public void setGridOfCards(PlayableGrid pg) {
        this.gridOfCards = pg;
    }
}

