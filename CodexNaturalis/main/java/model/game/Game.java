package main.java.model.game;

import main.java.Exceptions.ColorAlreadyTakenException;
import main.java.model.card.ObjectiveCard;
import main.java.model.player.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

public class Game {
    private int id = 0;

    private ArrayList<Color> availableColors;

    private ArrayList<Player> players;

    private CommonArea commonArea;

    private int maxPlayers;

    private Player host;

    public Game() {
        this.initializeCommonArea();
        this.initializeGame();
    }

    public Game(Player host) {
        this.initializeCommonArea();
        this.initializeGame(host);
    }

    private void initializeCommonArea() {
        commonArea = new CommonArea(2, 2, 2,
                "main/resources/json/resource.json",
                "main/resources/json/gold.json",
                "main/resources/json/starter.json",
                "main/resources/json/objective.json");
    }

    private void initializeGame() {
        players = new ArrayList<>();
    }

    private void initializeGame(Player player) {
        this.initializeGame();
        host = player;
        players.add(host);
        player.setCommonArea(commonArea);
        availableColors = new ArrayList<>(Arrays.asList(Color.values()));
        player.setColor(availableColors.getFirst());
        availableColors.removeFirst();
    }

    /**
     * Getters & Setters:
     */

    public void setId(int id) {
        this.id = id;
    }

    public void setCommonArea(CommonArea commonArea) {
        this.commonArea = commonArea;
    }

    public void setHost(Player host) {
        this.host = host;
    }

    public void setPlayers(ArrayList<Player> players) {
        this.players = players;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public void setAvailableColors(ArrayList<Color> availableColors) {
        this.availableColors = availableColors;
    }

    public int getId() {
        return id;
    }

    public ArrayList<Color> getAvailableColors() {
        return availableColors;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public Player getHost() {
        return host;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }

    public CommonArea getCommonArea() {
        return commonArea;
    }

    public boolean isFull() {
        return players.size() == maxPlayers;
    }

    public void addPlayer(Player player) {
        players.add(player);
        player.setCommonArea(commonArea);
    }

    /**
     * @param player player to set a color
     * @param color color associates to the token of the palyer
     * @throws ColorAlreadyTakenException
     */
    public void setColorOfAPlayer(Player player, Color color) throws ColorAlreadyTakenException {
        boolean colorIsAvailable = false;
        for (Color c : availableColors) {
            if (c == color) {
                colorIsAvailable = true;
                availableColors.remove(c);
                break;
            }
        }
        if (!colorIsAvailable) {
            throw new ColorAlreadyTakenException(color + " is taken already!");
        } else {
            player.setColor(color);
        }
    }

    /**
     * For each player are drawn one starter card and two objective cards.
     * The starter card is put in the main hand, and the objective card are put in a second hand.
     * During the first turn, the starter card is placed and the secret objective is chosen.
     */
    public void setUpGame() {

        Iterator<Player> playersIterator = getPlayers().iterator();
        ArrayList<ObjectiveCard> obejectiveCards = new ArrayList<>();

        while (playersIterator.hasNext()) {
            Player player = playersIterator.next();
            player.setStarterCard(commonArea.drawFromStarterDeck());
            obejectiveCards.add(commonArea.drawFromObjectiveDeck());
            obejectiveCards.add(commonArea.drawFromObjectiveDeck());
            player.setObjectiveCards(obejectiveCards);
        }
    }

    @Override
    public String toString() {
        return "Game{" +
                "id=" + id +
                ", availableColors=" + availableColors +
                ", players=" + players +
                ", commonArea=" + commonArea +
                ", maxPlayers=" + maxPlayers +
                ", host=" + host +
                '}';
    }

}