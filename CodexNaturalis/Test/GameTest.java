package Test;

import main.java.model.game.Color;
import main.java.model.game.CommonArea;
import main.java.model.game.Game;
import main.java.model.player.Player;
import org.junit.Test;

import java.util.ArrayList;

public class GameTest {

    @Test
    public void joinPlayer() {
    }

    @Test
    public void getPlayers() {
    }

    @Test
    public void setUpGame() {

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

    @Test
    public void getCommonArea() {
    }

}