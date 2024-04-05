package main.java.model.player.playarea;

import main.java.model.card.Item;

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
     * Counter that tracks each item in the card grid.
     */
    private Map<Item,Integer> counterItem;

    PlayableGrid(Integer width,Integer height){
        this.width = width;
        this.height = height;
        grid = new PlayableCard[width][height];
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
        if(grid[card.getPlacement().getpositionX()][card.getPlacement().getpositionY()] != null){
            throw new RuntimeException("There is this card" +
                    "["+
                    grid[card.getPlacement().getpositionX()][card.getPlacement().getpositionY()].toString()+
                    "] " +
                    "in the same place["+
                    card.getPlacement().toString()+
                    "] to set new one.");
        }else {
            grid[card.getPlacement().getpositionX()][card.getPlacement().getpositionY()] = card;
        }
    }

    public PlayableCard getCard(PlacementCard placementOfTheCard)throws RuntimeException{
        if(grid[placementOfTheCard.getpositionX()][placementOfTheCard.getpositionY()] == null){
            throw new RuntimeException("There is no card in the place" +
                    "["+
                    placementOfTheCard
                    +"]");
        }
        return grid[placementOfTheCard.getpositionX()][placementOfTheCard.getpositionY()];
    }

    public Integer getWidth() {
        return width;
    }

    public Integer getHeight() {
        return height;
    }

    public PlayableCard[][] getGrid() {
        return grid;
    }
}
