package main.java.model.player.playarea;

public class PlacementCard {
    private Integer positionX;
    private Integer positionY;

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

    public void setPositionX(Integer positionX) {
        this.positionX = positionX;
    }

    public void setPositionY(Integer positionY) {
        this.positionY = positionY;
    }

    @Override
    public String toString() {
        return "PlacementCard{" +
                "positionX=" + positionX +
                ", positionY=" + positionY +
                '}';
    }
}
