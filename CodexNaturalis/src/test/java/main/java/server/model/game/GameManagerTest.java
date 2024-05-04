package main.java.server.model.game;

import main.java.server.controller.GameController;
import main.java.server.model.player.Player;
import main.java.server.remoteInterfaces.GameControllerInterface;
import org.junit.jupiter.api.Test;

import java.rmi.RemoteException;

import static org.junit.jupiter.api.Assertions.*;

class GameManagerTest {

    @Test
    void createGame() throws RemoteException {


            Game game = new Game();

            GameControllerInterface gameController = new GameController(game);




        }
    }
