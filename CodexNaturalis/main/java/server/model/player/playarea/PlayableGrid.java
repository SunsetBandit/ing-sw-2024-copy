package main.java.server.model.player.playarea;

import main.java.server.model.card.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * The class PlayableGrid is used to check lot of parameters that we need to score points and to place cards.
 * This class has also the playing field of each player. It's a matrix, using a XY coordinate system.
 * */

public class PlayableGrid implements Serializable {
    /**
     * Max width of the grid.
     */
    private final Integer width;

    /**
     * Max height of the grid.
     */
    private final Integer height;

    /**
     * The grid to place the cards of the player.
     */
    private PlayableCard[][] grid;

    /**
     * The origin of the grid;
     */
    private PlayableCard origin;

    /**
     * Counter that tracks each item in the card grid.
     */
    private Map<Item, Integer> counterItem;

    /**
     * This object is the playing field of each player. It's a matrix, using a XY coordinate system.
     *  Constructor of PlayableGrid:
     *  @param height the height of the grid
     *  @param width the width of the grid
     */

    public PlayableGrid(Integer width, Integer height) {
        this.width = width;
        this.height = height;
        grid = new PlayableCard[height][width];
        this.initializeCounterItem();
    }

    /**
     * This map is a counter for every item present in the field.
     */
    private void initializeCounterItem() {
        this.counterItem = new HashMap<>();
        for (Item item : Item.values()) {
            this.counterItem.put(item, 0);
        }
    }

    /**
     * Increments the number of occurrences of a specific item
     * @param item the item we are going to count the occurrences
     */
    public void incrementCounterItem(Item item) {
        Integer counter = this.counterItem.get(item);
        this.counterItem.put(item, ++counter);
    }

    /**
     * Decrements the number of occurrences of a specific item
     * @param item the item we are going to decrement the occurrences
     */
    private void decrementCounterItem(Item item) {
        Integer counter = this.counterItem.get(item);
        this.counterItem.put(item, counter == 0 ? counter : --counter);
    }

    /**
     * Counts the number of occurrences of a specific item
     * @param card the card from which we are going to count the item
     * @param subGrid the grid where the item is
     */
    private void updateCounter(PlayableCard[] subGrid, PlayableCard card) {

        if(card.getPlayingCard() instanceof StarterCard && !card.getPlayingCard().isSide()){
            ArrayList<Item> starterCenter = !card.getPlayingCard().isSide() ?
                    ((StarterCard)card.getPlayingCard()).getFaceUpItem() : new ArrayList<>();
            for(Item item: starterCenter){
                incrementCounterItem(item);
            }
        }
            if(card.getPlayingCard().isSide() && !(card.getPlayingCard() instanceof StarterCard)){
                incrementCounterItem(card.getPlayingCard().getKingdom());
            }
            ArrayList<Item> corners = !card.getPlayingCard().isSide() ?
                    card.getPlayingCard().getFaceUpCorners() : card.getPlayingCard().getFaceDownCorners();
            for (int index = 0; index < corners.size(); index++) {
                if (index < 4) {
                    if (subGrid[index] != null) {
                        int indexCorner;
                        if (index < 2) indexCorner = index + 2;
                        else indexCorner = index - 2;
                        this.decrementCounterItem(
                                !subGrid[index].getPlayingCard().isSide() ?
                                        subGrid[index].getPlayingCard().getFaceUpCorners().get(indexCorner) :
                                        subGrid[index].getPlayingCard().getFaceDownCorners().get(indexCorner)
                        );
                    }
                }
                if ((corners.get(index) != Item.EMPTY) && (corners.get(index) != Item.BLOCKED))
                    this.incrementCounterItem(corners.get(index));
            }

    }

    /**
     * Returns the points of the given gold card.
     * @param card the gold card we are going to check
     * @return the points of the given gold card
     */
    private int collectPointsOfAGoldCard(GoldCard card) {
        int points = 0;
        if (card.getReward() == Item.CORNERS) {
            PlayableCard[] nearCards = this.getSubGridOfCards(
                    this.findCard(card).getPlacement()
            );
            for (PlayableCard nearCard : nearCards) {
                if (nearCard != null) points+= 2;
            }
        } else {
            if (card.getReward() != Item.EMPTY)
                points = card.getPoints() * this.getCounterItem(card.getReward());
            else
                points = card.getPoints();
        }
        return points;
    }

    /**
     * Returns the points of the given card.
     * @param card the generic card we are going to check
     */
    public Integer collectPointsOfACard(PlayingCard card) {
        if (card instanceof GoldCard)
            return this.collectPointsOfAGoldCard((GoldCard) card);
        return card instanceof StarterCard ? 0 : ((ResourceCard) card).getPoints();
    }

    /**
     * Returns the position of the given card.
     * @param card the generic card we are going to find
     */
    public PlayableCard findCard(PlayingCard card) {
        for (int row = 0; row < height; row++) {
            for (int coloumn = 0; coloumn < width; coloumn++) {
                if (grid[row][coloumn] != null) {
                    if (grid[row][coloumn].getPlayingCard().equals(card))
                        return grid[row][coloumn];
                }
            }
        }
        return null;
    }

    /**
     * Inserts the given card in the grid. An error is returned if the position is invalid.
     * @param card the generic card we are going to check
     * @throws RuntimeException RuntimeException
     */
    public void putCard(PlayableCard card) throws RuntimeException {
        if (this.isPlacementValid(card.getPlacement())) {
            PlacementCard projection = this.projectsPlacement(card.getPlacement());
            if (grid[projection.getpositionY()][projection.getpositionX()] != null) {
                throw new RuntimeException("There is a card in the same place.");
            } else {
                this.updateCounter(this.getSubGridOfCards(card.getPlacement()), card);
                grid[projection.getpositionY()][projection.getpositionX()] = card;
            }
        } else throw new RuntimeException("Impossible to place card because the position is out of bound.");
    }

    /**
     * Gets the card in the specified position of the grid.
     * @param placement the placement where the card is placed
     */
    public PlayableCard getCard(PlacementCard placement) {
        if (this.isPlacementValid(placement) && this.getOrigin()!=null) {
            PlacementCard projection = this.projectsPlacement(placement);
            return grid[projection.getpositionY()][projection.getpositionX()];
        }
        return null;
    }

    /**
     * Finds a card by coordinates
     * @param x coordinates x
     * @param y coordinates y
     * @return the card
     * */
    public PlayableCard getCardByCoords(int x, int y) {
        PlacementCard placement = new PlacementCard(x, y);
        if (this.isPlacementValid(placement)) {
            PlacementCard projection = projectsPlacement(placement);
            return grid[projection.getpositionY()][projection.getpositionX()];
        }
        return null;
    }

    /**
     * Returns a copy of the grid.
     */
    public PlayableCard[][] getGrid() {
        // Return a copy of the grid to avoid unexpected modification on original grid.
        PlayableCard[][] gridCopy = new PlayableCard[grid.length][];
        for (int i = 0; i < grid.length; i++) {
            gridCopy[i] = grid[i].clone();
        }
        return gridCopy;
    }

    /**
     *  The project of the placement
     *  @param placement the placement of which we want the projection
     *  @return the projection
     *  */
    private PlacementCard projectsPlacement(PlacementCard placement) {
        PlacementCard projection = new PlacementCard(
                placement.getpositionX() + 49/*origin.getPlacement().getpositionX()*/,
                placement.getpositionY() - 49)/*origin.getPlacement().getpositionY())*/;
        if (projection.getpositionY() < 0)
            projection.setPositionY((-1) * projection.getpositionY());

        return projection;
    }


    /**
     * Sets the origin of the grid
     * @param origin the origin we want to set
     */
    public void setOrigin(PlayableCard origin) {
        this.origin = origin;
        grid[origin.getPlacement().getpositionY()][origin.getPlacement().getpositionX()] = origin;
        this.updateCounter(this.getSubGridOfCards(new PlacementCard(0, 0)), origin);
    }

    /**
     * Checks if the placement of a card is a valid position
     * @param placement The placement we want to check
     * @return true if is valid, false if not
     */
    private boolean isPlacementValid(PlacementCard placement) {
        return (((placement.getpositionX() < (width / 2)) && (placement.getpositionY() < (height / 2))) &&
                ((placement.getpositionX() > (-1) * (width / 2)) && (placement.getpositionY() > (-1) * (height / 2))));
    }

    /**
     * Get the 4 cards around the given placement
     * @param placement the placement of the card we want to analyze
     * @return the 4 cards around the given placement
     */
    public PlayableCard[] getSubGridOfCards(PlacementCard placement) {

        PlayableCard[] subGrid = null;

        if (this.isPlacementValid(placement)) {
            subGrid = new PlayableCard[4];
            PlacementCard p = new PlacementCard(placement.getpositionX() - 1, placement.getpositionY() + 1);
            subGrid[0] = this.getCard(p);
            p.setPositionX(placement.getpositionX() + 1);
            p.setPositionY(placement.getpositionY() + 1);
            subGrid[1] = this.getCard(p);
            p.setPositionX(placement.getpositionX() + 1);
            p.setPositionY(placement.getpositionY() - 1);
            subGrid[2] = this.getCard(p);
            p.setPositionX(placement.getpositionX() - 1);
            p.setPositionY(placement.getpositionY() - 1);
            subGrid[3] = this.getCard(p);

        }
        return subGrid;
    }

    /**
     * Returns a list of cards of the same kingdom
     * @param kingdom the kingdom of the card we want to check
     * @return list of cards of the same kingdom
     */
    private ArrayList<PlayableCard> getCardsOfTheSameKingdom(Item kingdom) {
        ArrayList<PlayableCard> cards = new ArrayList<>();
        for (int row = height - 1; row > -1; row--) {
            for (int coloumn = height - 1; coloumn > -1; coloumn--) {
                if (grid[row][coloumn] != null) {
                    if (grid[row][coloumn].getPlayingCard().getKingdom() == kingdom)
                        cards.add(grid[row][coloumn]);
                }
            }
        }
        return cards;
    }

    /**
     * Given a card and objective, checks if the card is part of the given objective pattern.
     * In this case the Diagonal pattern.
     * @param objective the objective card
     * @param card the card to check
     */
    private boolean isSatisfiesTheObjectiveDiagonal(Objective objective, PlayableCard card) {

        boolean occurrenceOfTheObjectiveFound = true;

        PlacementCard placementCardToCheck = new PlacementCard(card.getPlacement().getpositionX(), card.getPlacement().getpositionY());

        for (int indexOfTheCard = 1; indexOfTheCard < objective.getItem().size() && occurrenceOfTheObjectiveFound; indexOfTheCard++) {
            if (objective.isSymmetricY() && objective.isSymmetricX()) {
                placementCardToCheck.setPositionY(placementCardToCheck.getpositionY() - indexOfTheCard);
                placementCardToCheck.setPositionX(placementCardToCheck.getpositionX() - indexOfTheCard);
            } else if (objective.isSymmetricY()) {
                placementCardToCheck.setPositionY(placementCardToCheck.getpositionY() + indexOfTheCard);
                placementCardToCheck.setPositionX(placementCardToCheck.getpositionX() - indexOfTheCard);
            } else if (objective.isSymmetricX()) {
                placementCardToCheck.setPositionY(placementCardToCheck.getpositionY() - indexOfTheCard);
                placementCardToCheck.setPositionX(placementCardToCheck.getpositionX() + indexOfTheCard);
            } else {
                placementCardToCheck.setPositionY(placementCardToCheck.getpositionY() + indexOfTheCard);
                placementCardToCheck.setPositionX(placementCardToCheck.getpositionX() + indexOfTheCard);
            }
            PlayableCard cardToCheck = this.getCard(placementCardToCheck);
            //System.out.println("reference:" + card + " correlate: " + cardToCheck);
            if (cardToCheck != null) {
                if ((cardToCheck.getPlayingCard().getKingdom() != objective.getItem().get(indexOfTheCard)) || cardToCheck.isObjectiveChecked())
                    occurrenceOfTheObjectiveFound = false;
                else {
                    cardToCheck.setObjectiveChecked(true);
                    placementCardToCheck.setPositionY(card.getPlacement().getpositionY());
                    placementCardToCheck.setPositionX(card.getPlacement().getpositionX());
                }
            } else
                occurrenceOfTheObjectiveFound = false;
        }
        return occurrenceOfTheObjectiveFound;
    }

    /**
     * Given a card and objective, checks if the cart is part of the given objective pattern.
     * In this case the L pattern.
     * @param objective the objective card
     * @param card      the card to check
     */
    private boolean isSatisfiesTheObjectiveLetterL(Objective objective, PlayableCard card) {

        boolean occurrenceOfTheObjectiveFound = true;

        PlacementCard placementCardToCheck = new PlacementCard(
                objective.isSymmetricY() ? card.getPlacement().getpositionX() + 1 : card.getPlacement().getpositionX() - 1,
                card.getPlacement().getpositionY());

        for (int indexOfTheCard = 1; indexOfTheCard < objective.getItem().size() && occurrenceOfTheObjectiveFound; indexOfTheCard++) {
            if (objective.isSymmetricX()) {
                placementCardToCheck.setPositionY(placementCardToCheck.getpositionY() - indexOfTheCard);
                if (indexOfTheCard > 1)
                    placementCardToCheck.setPositionY(placementCardToCheck.getpositionY() - 1);
            } else {
                placementCardToCheck.setPositionY(placementCardToCheck.getpositionY() + indexOfTheCard);
                if (indexOfTheCard > 1)
                    placementCardToCheck.setPositionY(placementCardToCheck.getpositionY() + 1);
            }
            PlayableCard cardToCheck = this.getCard(placementCardToCheck);
            if (cardToCheck != null) {
                if (cardToCheck.getPlayingCard().getKingdom() != objective.getItem().get(indexOfTheCard) || cardToCheck.isObjectiveChecked())
                    occurrenceOfTheObjectiveFound = false;
                else {
                    cardToCheck.setObjectiveChecked(true);
                    placementCardToCheck.setPositionY(card.getPlacement().getpositionY());
                }
            } else
                occurrenceOfTheObjectiveFound = false;
        }
        return occurrenceOfTheObjectiveFound;
    }

    /**
     * Counts how many times an objective is reached.
     * @param objectiveCard the objective we want to count
     * @return the times we reach the goals of the objective card
     */
    private int numberOfOccurrencesOfTheObjective(ObjectiveCard objectiveCard) {
        Objective objective = objectiveCard.getObjective();
        int numberOfOccurrencesOfTheObjective = 0;
        switch (objective.getType()) {
            case DIAGONAL, LETTER_L -> {
                ArrayList<PlayableCard> cards = this.getCardsOfTheSameKingdom(objective.getItem().getFirst());
                for (PlayableCard card : cards) {
                    if (objective.getType() == Objective.Type.DIAGONAL)
                        numberOfOccurrencesOfTheObjective += this.isSatisfiesTheObjectiveDiagonal(objective, card) ?
                                1 : 0;
                    else
                        numberOfOccurrencesOfTheObjective += this.isSatisfiesTheObjectiveLetterL(objective, card) ?
                                1 : 0;
                }
                this.resetObjectiveFlags();
            }
            case THREE_OBJECTS, TWO_OBJECTS -> {
                HashMap<Item, Integer> occurrenceOfTheItemInObjective = new HashMap<>();
                for (Item item : objective.getItem()) {
                    occurrenceOfTheItemInObjective.merge(item, 1, Integer::sum);
                }
                if (occurrenceOfTheItemInObjective.values().size() > 1) {
                    int minNumberOfOccurrence = 4 * width * height;
                    Item itemAssociatesOfMinNumberOfOccurrence = Item.EMPTY;
                    for (Item item : objective.getItem()) {
                        if (occurrenceOfTheItemInObjective.get(item) < minNumberOfOccurrence) {
                            minNumberOfOccurrence = occurrenceOfTheItemInObjective.get(item);
                            itemAssociatesOfMinNumberOfOccurrence = item;
                        }
                    }
                    if (itemAssociatesOfMinNumberOfOccurrence != Item.EMPTY)
                        numberOfOccurrencesOfTheObjective += counterItem.get(itemAssociatesOfMinNumberOfOccurrence) /
                                occurrenceOfTheItemInObjective.get(itemAssociatesOfMinNumberOfOccurrence);
                } else {
                    Item item = objective.getItem().getFirst();
                    numberOfOccurrencesOfTheObjective += counterItem.get(item) / occurrenceOfTheItemInObjective.get(item);
                }
            }
            default -> throw new IllegalStateException("Unexpected value: " + objective.getType());
        }

        return numberOfOccurrencesOfTheObjective;
    }

    /**
     * Returns the points obtained from an objective card.
     * @param card objective card we want to analyze
     * @return the points obtained from an objective card
     */
    public int collectPointsOfAObjectiveCard(ObjectiveCard card) {
        return card.getPoints() * this.numberOfOccurrencesOfTheObjective(card);
    }

    /**
     * Prints the number of occurrences of each item.
     */
    public void printCounterOfItems() {
        for (Item item : Item.values()) {
            System.out.println("Counter of " + item.toString() + ": " + counterItem.get(item));
        }
    }

    /**
     * Resets the flags of the objective
     * */
    private void resetObjectiveFlags() {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (grid[i][j] != null) grid[i][j].setObjectiveChecked(false);
            }
        }
    }

    /**
     * Prints the grid:
     */
    public void showGrid() {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (grid[i][j] == null)
                    System.out.print("o");
                else
                    System.out.print("X");
            }
            System.out.println();
        }
    }

    /**
     * Prints the Cards of the grid:
     */
    public void showCards() {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (grid[i][j] != null)
                    System.out.print(grid[i][j].toString() + "\n");
            }
        }
    }

    /**
     * Getters:
     */
    public Integer getCounterItem(Item item) {
        return counterItem.get(item);
    }

    public Map<Item, Integer> getCounter() {
        return counterItem;
    }

    public Integer getWidth() {
        return width;
    }

    public Integer getHeight() {
        return height;
    }

    public PlayableCard getOrigin() {
        return origin;
    }

    public void setOrigin1(PlayableCard origin) {
        this.origin = origin;
    }

    public void setGrid(PlayableCard[][] grid){
        this.grid = grid;
    }
}
