package main.java.server.model.player.playarea;

import java.io.Serializable;

public class PlacementCard implements Serializable {
    private Integer positionX;
    private Integer positionY;

    /** This object represents the placement of a card in the playable grid, using a XY coordinate system.*/
    public PlacementCard(Integer positionX, Integer positionY) {
        this.positionX = positionX;
        this.positionY = positionY;
    }

    /** Getters and setters:*/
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
        return "PlacementCard{" + "positionX=" + positionX + ", positionY=" + positionY + '}';
    }
}
