package main.java.view;

import main.java.server.model.card.Objective;
import main.java.server.model.card.ObjectiveCard;
import main.java.server.model.card.PlayingCard;
import main.java.server.model.game.CommonArea;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.game.managecards.Deck;
import main.java.server.model.player.Hand;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.model.player.playarea.PlayableGrid;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;

public interface DrawInterface {

    /** Methods for drawing the starting screen*/
    public void drawStartScreen(int screen);

    public void drawCommands(int screen);
    public void drawText(String text);
    public void drawLogo();

    /** Methods for drawing the lobby*/
    public void drawLobby(GameManager gameManager, int screen);

    public void drawGameList(GameManager gameManager);
    public void drawGame(Game game, GameManager gameManager,int index);
    public void drawPlayers(Game game,GameManager gameManager);
    public void drawChat(File file) throws IOException;

    /** Methods for drawing the main gameplay*/
    public void drawPlayingScreen(Player player, Game game);

    public void drawScoreboard(Game game);

    public void drawCommonArea(Game game, Player player);
    public void drawCard(PlayableCard card);
    public void drawDeck(Deck deck);
    public void drawObjective(ArrayList<Object> objectiveCards);
    public void drawItemCounter(Player player);
    public void drawHand(Player player);
    public void drawObjectiveHand(Player player);

    public void drawGrid(PlayableGrid playableGrid);
    public void drawGridLine(int x, int length,int y, PlayableGrid grid);

    /**Methods for drawing final screen*/
    public void drawFinalScreen(Game game);
    public void drawFinalRanking(ArrayList<Player> players);

    public void clear() throws IOException, InterruptedException;




}
