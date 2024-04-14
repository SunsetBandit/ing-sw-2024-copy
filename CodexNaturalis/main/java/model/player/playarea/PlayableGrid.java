package main.java.model.player.playarea;

import main.java.model.card.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class PlayableGrid {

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
    private final PlayableCard[][] grid;

    /**
     * The origin of the grid;
     */
    private PlayableCard origin;

    /**
     * Counter that tracks each item in the card grid.
     */
    private Map<Item, Integer> counterItem;

    PlayableGrid(Integer width, Integer height) {
        this.width = width;
        this.height = height;
        grid = new PlayableCard[height][width];
        this.initializeCounterItem();
    }

    private void initializeCounterItem() {
        this.counterItem = new HashMap<>();
        for (Item item : Item.values()) {
            this.counterItem.put(item, 0);
        }
    }

    private void incrementCounterItem(Item item) {
        Integer counter = this.counterItem.get(item);
        this.counterItem.put(item, ++counter);
    }

    private void decrementCounterItem(Item item) {
        Integer counter = this.counterItem.get(item);
        this.counterItem.put(item, --counter);
    }

    private void updateCounter(PlayableCard[] subGrid, PlayableCard card) {
        if (subGrid != null) {
            ArrayList<Item> corners = !card.getCard().isSide() ?
                    card.getCard().getFaceUpCorners() : card.getCard().getFaceDownCorners();
            for (int index = 0; index < corners.size(); index++) {
                if (index < 4) {
                    if (subGrid[index] != null) {
                        int indexCorner;
                        if (index < 2) indexCorner = index + 2;
                        else indexCorner = index - 2;
                        this.decrementCounterItem(
                                !subGrid[index].getCard().isSide() ?
                                        subGrid[index].getCard().getFaceUpCorners().get(indexCorner) :
                                        subGrid[index].getCard().getFaceDownCorners().get(indexCorner)
                        );
                    }
                }
                if ((corners.get(index) != Item.EMPTY) && (corners.get(index) != Item.BLOCKED))
                    this.incrementCounterItem(corners.get(index));
            }
        }
    }

    public Integer getCounterItem(Item item) {
        return counterItem.get(item);
    }

    private Integer collectPointsOfAGoldCard(GoldCard card) {
        Integer points = 0;
        if (card.getReward() == Item.CORNERS) {
            PlayableCard[] nearCards = this.getSubGridOfCards(
                    this.findCard(card).getPlacement()
            );
            for (PlayableCard nearCard : nearCards) {
                if (nearCard != null) points++;
            }
        } else {
            if (card.getReward() != Item.EMPTY)
                points = card.getPoints() * this.getCounterItem(card.getReward());
            else
                points = card.getPoints();
        }
        return points;
    }

    public Integer collectPointsOfACard(PlayingCard card) {
        if (card instanceof GoldCard)
            return this.collectPointsOfAGoldCard((GoldCard) card);
        return card instanceof StarterCard?
                0: card instanceof ResourceCard ?
                ((ResourceCard) card).getPoints() : ((GoldCard) card).getPoints();
    }

    public PlayableCard findCard(PlayingCard card) {
        for (int row = 0; row < height; row++) {
            for (int coloumn = 0; coloumn < width; coloumn++) {
                if (grid[row][coloumn].getCard().equals(card))
                    return grid[row][coloumn];
            }
        }
        return null;
    }

    public void putCard(PlayableCard card) throws RuntimeException {
        if (this.isPlacementValid(card.getPlacement())) {
            PlacementCard projection = this.projectsPlacement(card.getPlacement());
            if (grid[projection.getpositionY()][projection.getpositionX()] != null) {
                throw new RuntimeException("There is a card in the same place to set the new one.");
            } else {
                this.updateCounter(this.getSubGridOfCards(card.getPlacement()), card);
                grid[projection.getpositionY()][projection.getpositionX()] = card;
            }
        } else throw new RuntimeException("Impossible to place card because the position is out of bound.");
    }

    public PlayableCard getCard(PlacementCard placement) {
        if (this.isPlacementValid(placement)) {
            PlacementCard projection = this.projectsPlacement(placement);
            return grid[projection.getpositionY()][projection.getpositionX()];
        }
        return null;
    }

    public Integer getWidth() {
        return width;
    }

    public Integer getHeight() {
        return height;
    }

    public PlayableCard[][] getGrid() {
        // Return a copy of the grid to avoid unexpected modification on original grid.
        PlayableCard[][] gridCopy = new PlayableCard[grid.length][];
        for (int i = 0; i < grid.length; i++) {
            gridCopy[i] = grid[i].clone();
        }
        return gridCopy;
    }

    private PlacementCard projectsPlacement(PlacementCard placement) {
        PlacementCard placementCard = new PlacementCard(
                placement.getpositionX() + origin.getPlacement().getpositionX(),
                placement.getpositionY() - origin.getPlacement().getpositionY());
        if (placementCard.getpositionY() < 0)
            placementCard.setPositionY((-1) * placementCard.getpositionY());
        return placementCard;
    }

    public PlayableCard getOrigin() {
        return origin;
    }

    public void setOrigin(PlayableCard origin) {
        this.origin = origin;
        grid[origin.getPlacement().getpositionY()][origin.getPlacement().getpositionX()] = origin;
        this.updateCounter(this.getSubGridOfCards(new PlacementCard(0, 0)), origin);
    }

    private boolean isPlacementValid(PlacementCard placement) {
        return ((placement.getpositionX() < (width / 2)) && (placement.getpositionY() < (height / 2))) ||
                ((placement.getpositionX() > (-1) * (width / 2)) && (placement.getpositionY() > (-1) * (height / 2)));
    }

    public PlayableCard[] getSubGridOfCards(PlacementCard placement) {
        PlayableCard[] subGrid = null;
        if (this.isPlacementValid(placement)) {
            subGrid = new PlayableCard[4];
            subGrid[0] = this.getCard(new PlacementCard(placement.getpositionX() - 1,
                    placement.getpositionY() + 1));
            subGrid[1] = this.getCard(new PlacementCard(placement.getpositionX() + 1,
                    placement.getpositionY() + 1));
            subGrid[2] = this.getCard(new PlacementCard(placement.getpositionX() + 1,
                    placement.getpositionY() - 1));
            subGrid[3] = this.getCard(new PlacementCard(placement.getpositionX() - 1,
                    placement.getpositionY() - 1));
        }
        return subGrid;
    }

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

    public void printCounterOfItems() {
        for (Item item : Item.values()) {
            System.out.println("Counter of " + item.toString() + ": " + counterItem.get(item));
        }
    }
}
