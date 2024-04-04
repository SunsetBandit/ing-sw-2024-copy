package main.java.model.player.playarea;

public class PlacementCard {
    final private Integer expectedPositionX;
    final private Integer expectedPositionY;

    public PlacementCard(Integer positionX, Integer positionY){
        this.expectedPositionX = positionX;
        this.expectedPositionY = positionY;
    }

    public Integer getExpectedPositionX() {
        return expectedPositionX;
    }

    public Integer getExpectedPositionY() {
        return expectedPositionY;
    }
}
