package main.java.model.player.playarea;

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
         *Check if the position is beneath one the bisector.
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
        return ((destination.getpositionX() % 2) == 0) ? ((destination.getpositionY() % 2) != 0) : ((destination.getpositionY() % 2) == 0);
    }
    private boolean isForbiddenPlaceY(PlacementCard destination){
        return ((destination.getpositionY() % 2) == 0) ? ((destination.getpositionX() % 2) != 0) : ((destination.getpositionX() % 2) == 0);
    }
    public boolean isEnableToPlaceACard(PlayableGrid grid, PlacementCard placement){
        if(this.isAForbiddenPlace(grid.getOrigin().getPlacement(),placement)){
            /*
            * TO DO: verify the nearby cards. And check the criteria to place.
            * */
        }
        return false;
    }

    public static void main(String[] args) {
        VerifierPlacement vf = new VerifierPlacement();
        for(int i=0;i<20;i++){
            for(int j=0;j<20;j++){
                if(vf.isAForbiddenPlace(new PlacementCard(0,0),new PlacementCard(i,j)))
                    System.out.print("("+i+","+j+")x");
                else
                    System.out.print("("+i+","+j+")o");
            }
            System.out.println();
        }
    }
}
