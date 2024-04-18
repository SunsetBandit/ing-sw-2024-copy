package Test;

import main.java.model.card.ObjectiveCard;
import main.java.model.game.Color;
import main.java.model.game.CommonArea;
import main.java.model.game.Game;
import main.java.model.game.Lobby;
import main.java.model.player.Player;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Iterator;

public class GameTest {

    @Test
    public void joinPlayer() {
    }

    @Test
    public void getPlayers() {
    }

    @Test
    public void setUpGame() {

        CommonArea commonArea=new CommonArea(2,2,2,
                "main/resources/json/resource.json",
                "main/resources/json/gold.json",
                "main/resources/json/starter.json",
                "main/resources/json/objective.json");
        ArrayList<Player> players = new ArrayList<>();
        Lobby lobby = new Lobby();
        Player p = new Player("SunsetBandit", Color.BLUE,commonArea,50,50,3,1);
        if (lobby.joinPlayer(p)){ System.out.println(p.getNickname()+ " joined");}
         p = new Player("Slanky06", Color.RED,commonArea,50,50,3,1);
        if (lobby.joinPlayer(p)){ System.out.println(p.getNickname()+ " joined");}
         p = new Player("Recept01", Color.YELLOW,commonArea,50,50,3,1);
        if (lobby.joinPlayer(p)){ System.out.println(p.getNickname()+ " joined");}
         p = new Player("Tostapane9", Color.GREEN,commonArea,50,50,3,1);
        if (lobby.joinPlayer(p)){ System.out.println(p.getNickname()+ " joined");}
        Game game=new Game (commonArea, players);








    }

    @Test
    public void getCommonArea() {

    }

}