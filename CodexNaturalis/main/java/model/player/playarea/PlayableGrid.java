package main.java.model.player.playarea;

import main.java.model.card.Item;
import main.java.model.card.StarterCard;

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
    private Map<Item,Integer> counterItem;

    PlayableGrid(Integer width,Integer height){
        this.width = width;
        this.height = height;
        grid = new PlayableCard[height][width];
        this.initializeCounterItem();
    }

    private void initializeCounterItem(){
        this.counterItem = new HashMap<>();
        for(Item item:Item.values()) {
            this.counterItem.put(item,0);
        }
    }

    private void updateCounterItem(Item item){
        Integer counter = this.counterItem.get(item);
        this.counterItem.put(item,counter++);
    }

    public Map<Item, Integer> getCounterItem() {
        return counterItem;
    }

    public void putCard(PlayableCard card)throws RuntimeException{
        if(this.isPlacementValid(card.getPlacement())) {
            PlacementCard projection = this.projectsPlacement(card.getPlacement());
            if (grid[projection.getpositionY()][projection.getpositionX()] != null) {
                throw new RuntimeException("There is this card" +
                        "[" +
                        grid[projection.getpositionY()][projection.getpositionX()] +
                        "] " +
                        "in the same place[" +
                        card.getPlacement() +
                        "] to set new one.");
            } else
                grid[projection.getpositionY()][projection.getpositionX()] = card;
        }
        else throw new RuntimeException("Impossible to place card because the position is out of bound.");
    }

    public PlayableCard getCard(PlacementCard placement){
        if(this.isPlacementValid(placement)) {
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

    private PlacementCard projectsPlacement(PlacementCard placement){
        PlacementCard placementCard = new PlacementCard(
                placement.getpositionX() + origin.getPlacement().getpositionX(),
                placement.getpositionY() - origin.getPlacement().getpositionY());
        if(placementCard.getpositionY() < 0)
            placementCard.setPositionY((-1)*placementCard.getpositionY());
        return placementCard;
    }

    private PlacementCard projectsCard(PlacementCard placement){
        return new PlacementCard(
                placement.getpositionX() - origin.getPlacement().getpositionX(),
                (-1)*(placement.getpositionY() - origin.getPlacement().getpositionY()));
    }

    public PlayableCard getOrigin() {
        return origin;
    }

    public void setOrigin(PlayableCard origin) {
        /*
        TO DO: check face to place.
        * */
        this.origin = origin;
        grid[origin.getPlacement().getpositionY()][origin.getPlacement().getpositionX()] = origin;
    }

    private boolean isPlacementValid(PlacementCard placement){
        return ((placement.getpositionX() < width) && (placement.getpositionY() < height)) ||
                ((placement.getpositionX() > (-1)*width) && (placement.getpositionY() > (-1)*height));
    }

    public PlayableCard[] getSubGridOfCards(PlacementCard placement){
        PlayableCard[] subGrid = null;
        final int maxLength = 4;
        if(this.isPlacementValid(placement)) {
            subGrid = new PlayableCard[maxLength];
            int index = 0;
        }
        return subGrid;
    }

    public void showGrid(){
        for(int i=0;i<width;i++){
            for(int j=0;j<height;j++){
                if(grid[i][j] == null)
                    System.out.print("o");
                else
                    System.out.print("X");
            }
            System.out.println();
        }
    }
}
