package main.java.model.player.playarea;

import main.java.model.card.*;

import java.util.ArrayList;
import java.util.HashMap;

public class Verifier {

    /** Checks if a coordinate is a valid place to put a card.
     * @param origin the grid origin
     * @param destination the coordinate to check*/
    public boolean isAForbiddenPlace(PlacementCard origin, PlacementCard destination) {
        /*
        The logic is from the origin there are 4 triangles of placements
        where the cards are forbidden to place.
        From the origin the 4 roots are placed:
        1 root: (origin.x,origin.y+1)
        2 root: (origin.x+1,origin.y)
        3 root: (origin.x,origin.y-1)
        4 root: (origin.x-1,origin.y)

        From each root is defined a triangle with these rules:
        a)Where the coordinate is differed from the origin,
        this coordinate will be incremented with +1 or -1 for each line.
        The absolute value of the coordinate defines the layer of the triangle.
        b)Where the coordinate is unchanged from the origin,
        this coordinate will be defined in this way:
        coordinate = abs(layer)-1
        calcCoordinate(coordinate){
            if(coordinate/2!=1)
                calcCoordinate(coordinate/2)
            else
                coordinate=0
        }
        This coordinate defines the forbidden place of the triangle.
        * */
        PlacementCard destinationRelativeFromOrigin = new PlacementCard(
                destination.getpositionX() - origin.getpositionX(),
                destination.getpositionY() - origin.getpositionY()
        );
        /*
         *Check if the position is in one of the 4 triangles.
         * */
        if ((destinationRelativeFromOrigin.getpositionY() < destinationRelativeFromOrigin.getpositionX()) &&
                (destinationRelativeFromOrigin.getpositionY() > (-1) * destinationRelativeFromOrigin.getpositionX())) {
            return this.isForbiddenPlaceX(destinationRelativeFromOrigin);
        } else if ((destinationRelativeFromOrigin.getpositionY() < destinationRelativeFromOrigin.getpositionX()) &&
                (destinationRelativeFromOrigin.getpositionY() < (-1) * destinationRelativeFromOrigin.getpositionX())) {
            return this.isForbiddenPlaceY(
                    new PlacementCard(destinationRelativeFromOrigin.getpositionX(),
                            (-1) * destinationRelativeFromOrigin.getpositionY()));
        } else if ((destinationRelativeFromOrigin.getpositionY() > destinationRelativeFromOrigin.getpositionX()) &&
                (destinationRelativeFromOrigin.getpositionY() < (-1) * destinationRelativeFromOrigin.getpositionX())) {
            return this.isForbiddenPlaceX(
                    new PlacementCard(
                            (-1) * destinationRelativeFromOrigin.getpositionX(),
                            destinationRelativeFromOrigin.getpositionY()
                    )
            );
        } else if ((destinationRelativeFromOrigin.getpositionY() > destinationRelativeFromOrigin.getpositionX()) &&
                (destinationRelativeFromOrigin.getpositionY() > (-1) * destinationRelativeFromOrigin.getpositionX())) {
            return this.isForbiddenPlaceY(destinationRelativeFromOrigin);
        }
        return false;
    }

    private boolean isForbiddenPlaceX(PlacementCard destination) {
        return ((destination.getpositionX() % 2) == 0) == ((destination.getpositionY() % 2) != 0);
    }

    private boolean isForbiddenPlaceY(PlacementCard destination) {
        return ((destination.getpositionY() % 2) == 0) == ((destination.getpositionX() % 2) != 0);
    }

    /** Checks if a card can be placed, and checks if the cost requirement is met if it's a gold card.
     * @param grid the playable field
     * @param card the card to place*/
    public boolean isEnableToPlaceACard(PlayableGrid grid, PlayableCard card) {
        boolean isEnable = !this.isAForbiddenPlace(grid.getOrigin().getPlacement(), card.getPlacement());
        if (isEnable && grid.getCard(card.getPlacement()) == null) {
            isEnable = this.isCardPlaceable(grid.getSubGridOfCards(card.getPlacement()));
            if (card.getCard() instanceof GoldCard)
                isEnable = this.isSatisfiesTheCostOfTheGoldCard(grid, (GoldCard) card.getCard());
        }
        return isEnable;
    }

    /** Checks if the player has enough resources to be able to place the given gold card.
     * @param grid the playable field
     * @param card the gold card to place*/
    public boolean isSatisfiesTheCostOfTheGoldCard(PlayableGrid grid, GoldCard card) {
        HashMap<Item, Integer> occorruncesOfTheItems = new HashMap<>();
        for (Item item : card.getCost()) {
            if (occorruncesOfTheItems.get(item) == null) {
                int occurrencesOfTheItem = 0;
                for (Item item1 : card.getCost()) {
                    if (item == item1) occurrencesOfTheItem++;
                }
                occorruncesOfTheItems.put(item, occurrencesOfTheItem);
            }
        }
        boolean isEnable = true;
        for (int indexItem = 0; (indexItem < Item.values().length) && isEnable; indexItem++) {
            Integer counterOfItemInTheGrid = grid.getCounterItem(Item.values()[indexItem]);
            Integer occurrencesOfTheItem = occorruncesOfTheItems.get(Item.values()[indexItem]) == null ?
                    0 : occorruncesOfTheItems.get(Item.values()[indexItem]);
            if (counterOfItemInTheGrid <= occurrencesOfTheItem)
                isEnable = false;
        }
        return isEnable;
    }

    /** Checks the surroundings of the card to play and checks if it's placeable.*/
    public boolean isCardPlaceable(PlayableCard[] subGridOfTheCardToPlace) {
        boolean placeable = true;
        boolean isACardToLink = false;
        for (int positionCardRelativeCardToPlace = 0;
             (positionCardRelativeCardToPlace < subGridOfTheCardToPlace.length) && (placeable);
             positionCardRelativeCardToPlace++) {
            if (subGridOfTheCardToPlace[positionCardRelativeCardToPlace] != null) {
                /*
                 * cards: 0 1 2 3
                 * corners: 2 3 0 1
                 * relationship between relative position of the card and the corner of the card to relate
                 * */
                int indexCorner;
                if (positionCardRelativeCardToPlace < 2) indexCorner = positionCardRelativeCardToPlace + 2;
                else indexCorner = positionCardRelativeCardToPlace - 2;

                PlayingCard card = subGridOfTheCardToPlace[positionCardRelativeCardToPlace].getCard();

                if ((!card.isSide() && (card.getFaceUpCorners().get(indexCorner) == Item.BLOCKED)) ||
                        (card.isSide() && (card.getFaceDownCorners().get(indexCorner) == Item.BLOCKED)))
                    placeable = false;
                isACardToLink = true;
            }

        }
        return placeable && isACardToLink;
    }
    public static void main(String[] args) {
        Verifier vf = new Verifier();
        for (int i = 20; i >= 0; i--) {
            for (int j = 0; j >= -20; j--) {
                if (vf.isAForbiddenPlace(new PlacementCard(0, 0), new PlacementCard(i, j)))
                    System.out.print("[" + i + "," + j + "]");
                else
                    System.out.print("(" + i + "," + j + ")");
            }
            System.out.println();
        }
        System.out.println("[x,y]:forbidden (x,y):allowed");
    }
}
