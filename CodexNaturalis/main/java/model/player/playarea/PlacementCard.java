package main.java.model.player.playarea;

public class PlacementCard {
    private final Integer positionX;
    private final Integer positionY;

    public PlacementCard(Integer positionX, Integer positionY){
        this.positionX = positionX;
        this.positionY = positionY;
    }

    public Integer getpositionX() {
        return positionX;
    }

    public Integer getpositionY() {
        return positionY;
    }
}
