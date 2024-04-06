package main.java.model.player.playarea;

import main.java.model.card.Item;

import java.util.ArrayList;

public class VerifierPlacement {

    public boolean isAForbiddenPlace(PlacementCard origin,PlacementCard destination){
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
        if((destinationRelativeFromOrigin.getpositionY()<destinationRelativeFromOrigin.getpositionX())&&
                (destinationRelativeFromOrigin.getpositionY()>(-1)*destinationRelativeFromOrigin.getpositionX())){
            return this.isForbiddenPlaceX(destinationRelativeFromOrigin);
        } else if ((destinationRelativeFromOrigin.getpositionY()<destinationRelativeFromOrigin.getpositionX())&&
                (destinationRelativeFromOrigin.getpositionY()<(-1)*destinationRelativeFromOrigin.getpositionX())) {
            return this.isForbiddenPlaceY(
                    new PlacementCard(destinationRelativeFromOrigin.getpositionX(),
                            (-1)*destinationRelativeFromOrigin.getpositionY()));
        }else if ((destinationRelativeFromOrigin.getpositionY()>destinationRelativeFromOrigin.getpositionX())&&
                (destinationRelativeFromOrigin.getpositionY()<(-1)*destinationRelativeFromOrigin.getpositionX())) {
            return this.isForbiddenPlaceX(
                    new PlacementCard(
                            (-1)*destinationRelativeFromOrigin.getpositionX(),
                            destinationRelativeFromOrigin.getpositionY()
                    )
            );
        }else if ((destinationRelativeFromOrigin.getpositionY()>destinationRelativeFromOrigin.getpositionX())&&
                (destinationRelativeFromOrigin.getpositionY()>(-1)*destinationRelativeFromOrigin.getpositionX())) {
            return this.isForbiddenPlaceY(destinationRelativeFromOrigin);
        }
        return false;
    }

    private boolean isForbiddenPlaceX(PlacementCard destination){
        return ((destination.getpositionX() % 2) == 0) == ((destination.getpositionY() % 2) != 0);
    }
    private boolean isForbiddenPlaceY(PlacementCard destination){
        return ((destination.getpositionY() % 2) == 0) == ((destination.getpositionX() % 2) != 0);
    }

    public boolean isEnableToPlaceACard(PlayableGrid grid, PlayableCard card){
        boolean isEnable = !this.isAForbiddenPlace(grid.getOrigin().getPlacement(),card.getPlacement());
        /*
         * TO DO: verify the nearby cards. And check the criteria to place.
         * */
        return isEnable;
    }

    public boolean isCardPlaceable(PlayableCard[] subGrid, PlayableCard card){
        boolean placeable = true;
        for(int positionCardRelativeCardToPlace=0;
            (positionCardRelativeCardToPlace<subGrid.length)&&(placeable);
            positionCardRelativeCardToPlace++){
            if(subGrid[positionCardRelativeCardToPlace]!=null){
                /*
                 * cards: 0 1 2 3
                 * corners: 2 3 0 1
                 * relationship between position relative the card and the corner of the card to relate
                 * */
                int indexCorner;
                if(positionCardRelativeCardToPlace < 2) indexCorner = positionCardRelativeCardToPlace + 2;
                else indexCorner = positionCardRelativeCardToPlace - 2;

                if(subGrid[positionCardRelativeCardToPlace].getCard().getCorners().get(indexCorner) == Item.BLOCKED)
                    placeable = false;
            }

        }
        return placeable;
    }

    public static void main(String[] args) {
        VerifierPlacement vf = new VerifierPlacement();
        for(int i=20;i>=0;i--){
            for(int j=0;j>=-20;j--){
                if(vf.isAForbiddenPlace(new PlacementCard(0,0),new PlacementCard(i,j)))
                    System.out.print("["+i+","+j+"]");
                else
                    System.out.print("("+i+","+j+")");
            }
            System.out.println();
        }
        System.out.println("[x,y]:forbidden (x,y):allowed");
    }
}
