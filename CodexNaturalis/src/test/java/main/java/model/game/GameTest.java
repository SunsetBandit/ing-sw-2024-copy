package main.java.model.game;

import main.java.model.player.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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
    void setColorOfAPlayer() {
    }

    @Test
    void setUpGame() {
    }
}