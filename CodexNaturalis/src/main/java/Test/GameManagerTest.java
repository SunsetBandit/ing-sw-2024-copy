package main.java.Test;

import main.java.server.controller.RMI.GameController;
import main.java.server.model.game.Game;
import main.java.server.remoteInterfaces.GameControllerInterface;
import org.junit.jupiter.api.Test;

import java.rmi.RemoteException;

class GameManagerTest {

    @Test
    void createGame() throws RemoteException {


            Game game = new Game();

            GameControllerInterface gameController = new GameController(game);




        }
    }
