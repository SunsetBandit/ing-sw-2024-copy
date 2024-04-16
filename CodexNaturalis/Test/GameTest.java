package Test;

import main.java.model.game.Color;
import main.java.model.game.CommonArea;
import main.java.model.game.Game;
import main.java.model.player.Player;

import java.util.ArrayList;

class GameTest {

    @org.junit.jupiter.api.Test
    void joinPlayer() {
    }

    @org.junit.jupiter.api.Test
    void getPlayers() {
    }

    @org.junit.jupiter.api.Test
    void setUpGame() {

        CommonArea commonArea=new CommonArea(2,2,2,  "main/resources/json/resource.json",
                "main/resources/json/gold.json",
                "main/resources/json/starter.json",
                "main/resources/json/objective.json");
        ArrayList<Player> players = new ArrayList<>();


        Game game=new Game (commonArea);
        for (int i = 0; i < 4; i++) {
            game.joinPlayer(new Player("gianni", Color.BLUE,commonArea,50,50,3,1));
        }

    }

    @org.junit.jupiter.api.Test
    void getCommonArea() {
    }

}