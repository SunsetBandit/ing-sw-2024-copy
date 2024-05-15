package src.test.Test;

import main.java.Exceptions.BlackColorException;
import main.java.Exceptions.ColorAlreadyTakenException;
import main.java.Exceptions.PlayerUndefinedException;
import main.java.server.model.game.Color;
import main.java.server.model.game.Game;
import main.java.server.model.player.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

class GameTest {

    Player playerTest;
    Game gameTest;

    @BeforeEach
    void setUp() {
        playerTest = new Player("amin");
        gameTest = new Game(playerTest);
        System.out.println(playerTest);
        System.out.println(gameTest);
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void setId() {
    }

    @Test
    void setCommonArea() {
    }

    @Test
    void setHost() {
    }

    @Test
    void setPlayers() {
    }

    @Test
    void setMaxPlayers() {
    }

    @Test
    void setAvailableColors() {
    }

    @Test
    void getId() {
    }

    @Test
    void getAvailableColors() {
    }

    @Test
    void getMaxPlayers() {
    }

    @Test
    void getHost() {
    }

    @Test
    void getPlayers() {
    }

    @Test
    void getCommonArea() {
    }

    @Test
    void isFull() {
    }

    @Test
    void addPlayer() {
    }

    @Test
    void testSetColorOfAPlayer() throws ColorAlreadyTakenException, BlackColorException, PlayerUndefinedException {
        Player player = new Player("gigi");
        Color color = Color.getColorByAbbreviation("blue");
       // ArrayList<Color> availableColors = new ArrayList<>(Arrays.asList(Color.values()));
        Game game = new Game(player);
        game.setColorOfAPlayer(player, color);
    }

    @Test
    void setUpGame() {
    }
}