package main.java.model.player;
import main.java.model.game.Color;
import main.java.model.card.*;
import main.java.model.game.CommonArea;
import main.java.model.game.Game;
import main.java.model.player.playarea.Hand;
import main.java.model.player.playarea.PlayableCard;
import main.java.model.player.playarea.PlayerArea;

import java.util.ArrayList;

public class Player {

    /**
     * Identifies the player in the game.
     */
    private String nickname;

    /**
     * Color associates to a player in the score track.
     */
    private Color color;

    /**
     * Score of the player. Updated when a player gains points.
     */
    private int score;

    /**
     * Own area of the player to locate cards.
     */
    private PlayerArea playerArea;

    /**
     * Own hand, maximum 3 cards to place in the grid.
     */
    private Hand<PlayableCard> hand;

    /**
     * Secret ObjectiveCard card to choose at the beginning of the game
     * between 2 ObjectiveCard cards.
     */
    private Hand<ObjectiveCard> secretObjective;

    /**
     * The game where the player is playing.
     */
    private Game game;

    /**
     *
     */
    public void draw(){}

    /**
     * Method that describe the routine of a player in a turn.
     */
    public void play(){}
}