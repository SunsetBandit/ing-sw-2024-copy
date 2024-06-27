package main.java.server.model.player.playarea;

import main.java.Exceptions.GoldCostException;
import main.java.server.model.card.GoldCard;
import main.java.server.model.card.Item;
import main.java.server.model.card.PlayingCard;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * The class Verifier verify if the card is playable or not on the field
 * */

public class Verifier implements Serializable {

    /** Checks if a coordinate is a valid place to put a card.
     * Description of the logic of the method:
     *
     *          The logic is from the origin there are 4 triangles of placements
     *         where the cards are forbidden to place.
     *         From the origin the 4 roots are placed:
     *         1 root: (origin.x,origin.y+1)
     *         2 root: (origin.x+1,origin.y)
     *         3 root: (origin.x,origin.y-1)
     *         4 root: (origin.x-1,origin.y)
     *
     *         From each root is defined a triangle with these rules:
     *         a)Where the coordinate is differed from the origin,
     *         this coordinate will be incremented with +1 or -1 for each line.
     *         The absolute value of the coordinate defines the layer of the triangle.
     *         b)Where the coordinate is unchanged from the origin,
     *         this coordinate will be defined in this way:
     *         coordinate = abs(layer)-1
     *         calcCoordinate(coordinate){
     *             if(coordinate/2!=1)
     *                 calcCoordinate(coordinate/2)
     *             else
     *                 coordinate=0
     *         }
     *         This coordinate defines the forbidden place of the triangle.
     * @param origin the grid origin
     * @param destination the coordinate to check
     * @return true if it can be placed,false if not
     * */
    public boolean isAForbiddenPlace(PlacementCard origin, PlacementCard destination) {

        PlacementCard destinationRelativeFromOrigin = new PlacementCard(
                destination.getpositionX() - origin.getpositionX(),
                destination.getpositionY() - origin.getpositionY()
        );
        /**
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

    /**
     * Boolean to check if the position in coordinates x is placeable
     * @param destination the position
     * @return true if is placeable,false if not
     * */
    private boolean isForbiddenPlaceX(PlacementCard destination) {
        return ((destination.getpositionX() % 2) == 0) == ((destination.getpositionY() % 2) != 0);
    }

    /**
     * Boolean to check if the position in coordinates y is placeable
     * @param destination the position
     * @return true if is placeable,false if not
     * */
    private boolean isForbiddenPlaceY(PlacementCard destination) {
        return ((destination.getpositionY() % 2) == 0) == ((destination.getpositionX() % 2) != 0);
    }

    /** Checks if a card can be placed, and checks if the cost requirement is met if it's a gold card.
     * @param grid the playable field
     * @param card the card to place
     * @return true if is placeable,false if not
     * */
    public boolean isEnableToPlaceACard(PlayableGrid grid, PlayableCard card) throws GoldCostException {

        PlacementCard starterPlacement = new PlacementCard(0,0);

        boolean isEnable = !this.isAForbiddenPlace(grid.getOrigin().getPlacement(), card.getPlacement());

        if(!(card.getPlacement().getpositionX()==0&&card.getPlacement().getpositionY()==0)){

            if (isEnable && grid.getCard(card.getPlacement()) == null) {
                isEnable = this.isCardPlaceable(grid.getSubGridOfCards(card.getPlacement()));

                if (card.getPlayingCard() instanceof GoldCard && !card.getPlayingCard().isSide())
                {
                    isEnable = this.isSatisfiesTheCostOfTheGoldCard(grid, (GoldCard) card.getPlayingCard());
                }
            }
        }else{
            isEnable=false;
        }
        return isEnable;
    }

    /** Checks if the player has enough resources to be able to place the given gold card.
     * @param grid the playable field
     * @param card the gold card to place
     * @return true if is placeable,false if not
     * */
    public boolean isSatisfiesTheCostOfTheGoldCard(PlayableGrid grid, GoldCard card) throws GoldCostException {

        boolean isEnable = true;

        HashMap<Item, Integer> occurrences =  new HashMap<>(grid.getCounter());  //todo check debug placing a forbidden gold

        ArrayList<Item> costList = card.getCost();

        for(Item item: costList){
            occurrences.replace(item, occurrences.get(item)-1);
        };
        for(Item item: costList){
            if(occurrences.get(item)<0){
                isEnable = false;

                throw new GoldCostException("You can't place this gold card because " +
                        "the cost constraint is not respected");
            }
        }

        for(Item item: costList){
            occurrences.replace(item, occurrences.get(item)+1);
        };
        return isEnable;
    }

    /** Checks the surroundings of the
     *  card to play and checks if it's placeable.
     *  @param subGridOfTheCardToPlace the grid we will check
     *  @return true if is placeable,false if not
     *  */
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

                PlayingCard card = subGridOfTheCardToPlace[positionCardRelativeCardToPlace].getPlayingCard();

                if ((!card.isSide() && (card.getFaceUpCorners().get(indexCorner) == Item.BLOCKED)) ||
                        (card.isSide() && (card.getFaceDownCorners().get(indexCorner) == Item.BLOCKED)))
                    placeable = false;
                isACardToLink = true;
            }

        }
        return placeable && isACardToLink;
    }
}

