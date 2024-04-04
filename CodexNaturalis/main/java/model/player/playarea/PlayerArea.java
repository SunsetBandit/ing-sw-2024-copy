package main.java.model.player.playarea;
import main.java.model.card.*;
import main.java.model.game.CommonArea;

import java.util.HashMap;
import java.util.Map;

public class PlayerArea {
    /**
     * Max width of the grid.
     */
    static public Integer width = 3;
    /**
     * Max height of the grid.
     */
    static public Integer height = 3;
    /**
     * The grid to place the cards of the player.
     */
    private PlayingCard[][] gridOfCards;
    /**
     * Counter that tracks each item in the card grid.
     */
    private Map<Item,Integer> counterItem;

    PlayerArea(){
        this.gridOfCards = new PlayingCard[PlayerArea.width][PlayerArea.height];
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

    /**
     * @param starterCard The StarterCard to place at the beginning of a game
     * @throws RuntimeException Throws if the StarterCard is placed yet.
     */
    private void placeStarterCard(StarterCard starterCard) throws RuntimeException{
        /*
        * halfX and halfY are defined in 2 ways because the values of the grid
        * might be even or odd. And with the natural casting by division in int
        * we lose an increment.
        * */
        int halfX = PlayerArea.width % 2 == 0 ? (PlayerArea.width/2)-1 : (PlayerArea.width/2);
        int halfY = PlayerArea.height % 2 == 0 ? (PlayerArea.height/2)-1 : (PlayerArea.height/2);
        if(this.gridOfCards[halfX][halfY] != null)
            throw new RuntimeException("StarterCard is placed yet.");
        this.gridOfCards[halfX][halfY]  = starterCard;
    }

    /**
     * @param cardToPlace The card to place.
     * @param placeOfCard Which placement of the card in the grid.
     * @param faceToPlace Faceup or Facedown.
     * @throws RuntimeException Throws if a PlayingCard is placed yet in the placement defined.
     */
    private void placeCard(PlayingCard cardToPlace, PlacementCard placeOfCard, boolean faceToPlace) throws RuntimeException{
        if(placeOfCard.getExpectedPositionX() < PlayerArea.width || placeOfCard.getExpectedPositionY() < PlayerArea.height) {
            if (this.gridOfCards[placeOfCard.getExpectedPositionX()][placeOfCard.getExpectedPositionY()] != null)
                throw new RuntimeException("A PlayingCard is placed yet.");
            this.gridOfCards[placeOfCard.getExpectedPositionX()][placeOfCard.getExpectedPositionY()]
                    = cardToPlace;
        }else
            throw new RuntimeException("Impossible to place card because the position is out of bound.");
    }

    private void showGrid(){
        for(int x=0;x<=PlayerArea.width-1;x++){
            System.out.println("\n----------------");
            for(int y=0;y<=PlayerArea.height-1;y++) {
                if(this.gridOfCards[x][y] == null)
                    System.out.print("<>");
                else
                    System.out.print("<"+this.gridOfCards[x][y].toString()+">");
            }
        }
    }

    public static void main(String[] args) {
        PlayerArea playerArea = new PlayerArea();
        try {
            CommonArea commonArea = new CommonArea(2,2,2,
                    "main/resources/cardDB.csv");
            playerArea.placeStarterCard((StarterCard) commonArea.drawFromStarterDeck());
            playerArea.placeCard((PlayingCard) commonArea.drawCardFromResourceDeck(),
                    new PlacementCard(0,1),true);
        }catch (RuntimeException exception) {
            System.out.println(exception.getMessage());
        }
        playerArea.showGrid();
    }
}
