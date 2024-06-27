package main.java.server.model.game;

import main.java.Exceptions.*;
import main.java.server.model.card.ObjectiveCard;
import main.java.server.model.player.Player;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

/**
 * The class Game represent all the stuff of a classic game
 * */

public class Game implements Serializable {
    /**
     * A boolean to check if the game is started or not
     * */
    private boolean started = false;
    /**
     * Initialize a Game notifier
     * */
    private GameNotifier gameNotifier = new GameNotifier(this);
    /**
     * The id of the game
     * */
    private int id = 0;
    /**
     * The list of the available colors
     * */
    private ArrayList<Color> availableColors;
    /**
     * The list of the players in the game
     * */
    private ArrayList<Player> players;
    /**
     * The common area of the game
     * */
    private CommonArea commonArea;
    /**
     * The max number of the players
     * */
    private int maxPlayers = 4;
    /**
     * The host of the game
     * */
    private Player host;
    /**
     * The first player of the game
     * */
    private FirstPlayer firstPlayer;

    /**
     * Constructor of Game:
     * @param id the id of the game
     * @param host the host of the game*/

    public Game(Player host, int id) {
        this.initializeCommonArea();
        this.initializeGame(host);
        this.id = id;
    }

    /**
     * A private class that manages all the actions that the first player can do
     * */
    private static class FirstPlayer implements Serializable{
        /**
         * The player
         * */
        private Player player;
        /**
         * The color of the player*/
        private Color color;

        /**
         * Generic constructor
         * */
        FirstPlayer() {
        }

        /**
         * Constructor of FirstPlayer:
         * @param player the player that has to be the first
         * @param color the color of the player*/

        FirstPlayer(Player player, Color color) {
            this.player = player;
            this.color = color;
        }

        /**
         * Getters and Setters
         * */
        public Color getColor() {
            return color;
        }

        public void setColor(Color color) {
            this.color = color;
        }

        public Player getPlayer() {
            return player;
        }

        public void setPlayer(Player player) {
            this.player = player;
        }
    }

    /**
     * Generic constructor that call two methods that initialize the common area and the game
     * */
    public Game() {
        this.initializeCommonArea();
        this.initializeGame();
    }
    /**
     * Generic constructor that initialize the common area and the game with the host:
     * @param host the host of the game
     * */
    public Game(Player host) {
        this.initializeCommonArea();
        this.initializeGame(host);
    }

    /**
     * Method that initialize the common area taking all the stuff from the json files
     * */
    private void initializeCommonArea() {
        commonArea = new CommonArea(2, 2, 2,
                "main/resources/json/resource.json",
                "main/resources/json/gold.json",
                "main/resources/json/starter.json",
                "main/resources/json/objective.json");

        /*riporto path relativi, ho dovuto mettere quelli assoluti per poter andare avanti a fare altro prchè altrimenti non mi girava il codice
                "main/resources/json/resource.json",
                "main/resources/json/gold.json",
                "main/resources/json/starter.json",
                "main/resources/json/objective.json");

         */
    }
    /**
     * Method that initialize the game
     * */
    private void initializeGame() {
        players = new ArrayList<>();
        firstPlayer = new FirstPlayer();
    }

    /**
     * Method that initialize the game taking a player who will become the host
     * @param player the player who will become the host
     * */
    private void initializeGame(Player player) {
        this.initializeGame();
        host = player;
        players.add(host);
        player.setCommonArea(commonArea);
        availableColors = new ArrayList<>(Arrays.asList(Color.values()));
        availableColors.remove(Color.BLACK);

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

    /**
     * Adds a player to the list of the players and adds the common area to the in question
     * */
    public void addPlayer(Player player) {
        players.add(player);
        player.setCommonArea(commonArea);
    }

    /**
     * Takes the player from his nickname
     * @param nickname the nickname of the player
     * @throws PlayerUndefinedException No players with this nickname
     * */
    public Player getPlayerByNickname(String nickname)throws PlayerUndefinedException {
        for (Player player : players) {
            if (Objects.equals(player.getNickname(), nickname)) return player;
        }
        throw new PlayerUndefinedException("There is no player with Nickname: " + nickname);
    }

    /**
     * Takes the player from his color
     * @param color the color of the player
     * @throws PlayerUndefinedException No players with this nickname
     * */
    public Player getPlayerByColor(Color color) throws PlayerUndefinedException {
        for (Player player : players) {
            if (player.getColor() == color) return player;
        }
        throw new PlayerUndefinedException("There is no player associated with: " + color);
    }

    /** Set the color to the player
     * @param player player to set a color
     * @param color  color associates to the token of the palyer
     * @throws ColorAlreadyTakenException Color has already been taken
     * @throws BlackColorException black color has already been chosen
     * @throws PlayerUndefinedException No players with this nickname
     */
    public void setColorOfAPlayer(Player player, Color color) throws ColorAlreadyTakenException, BlackColorException, PlayerUndefinedException {


        if (color != Color.BLACK) {
            boolean colorIsAvailable = false;
            for (Color c : availableColors) {
                if (c == color) {
                    colorIsAvailable = true;
                    availableColors.remove(c);
                    break;
                }
            }
            if (!colorIsAvailable) {

                    throw new ColorAlreadyTakenException(color + " is taken already by "+this.getPlayerByColor(color).getNickname());

            } else {
                player.setColor(color);
            }
        }else throw new BlackColorException("It is not possible to choose" + color +
                " because it is associated to the flow of the game");
    }


    /**
     * For each player are drawn one starter card and two objective cards.
     * The starter card is put in the main hand, and the objective card are put in a second hand.
     * During the first turn, the starter card is placed and the secret objective is chosen.
     * @throws NoPlayersInitializedException No players has been initialized
     */
    public void setUpGame() throws NoPlayersInitializedException{
        try {
            Iterator<Player> playersIterator = getPlayers().iterator();

            this.shufflePlayers();
            while (playersIterator.hasNext()) {
                Player player = playersIterator.next();
                player.setStarterCard(commonArea.drawFromStarterDeck());
                ArrayList<ObjectiveCard> obejectiveCards = new ArrayList<>();
                obejectiveCards.add(commonArea.drawFromObjectiveDeck());
                obejectiveCards.add(commonArea.drawFromObjectiveDeck());
                player.setObjectiveCards(obejectiveCards);
            }
                commonArea.addGoldCardToCommonGoldCards(commonArea.drawFromCardGoldDeck());
                commonArea.addGoldCardToCommonGoldCards(commonArea.drawFromCardGoldDeck());
                commonArea.addResourceCardToCommonResourceCards(commonArea.drawCardFromResourceDeck());
                commonArea.addResourceCardToCommonResourceCards(commonArea.drawCardFromResourceDeck());
                commonArea.addObjectiveToCommonObjectives(commonArea.drawFromObjectiveDeck());
                commonArea.addObjectiveToCommonObjectives(commonArea.drawFromObjectiveDeck());

        }catch(DeckIsFinishedException e){
            throw new RuntimeException("A deck was finished during setUpGame");
        }

       try{ gameNotifier.StartOfTheGame();}
       catch(Exception e){
           e.printStackTrace();
       }

    }

    /**
     * Shuffles all the players
     * @throws NoPlayersInitializedException No players has been initialized
     * */
    public void shufflePlayers() throws NoPlayersInitializedException {
        if (players == null) throw new NoPlayersInitializedException("there are no player to shuffle.");
        Collections.shuffle(players);
        firstPlayer.setPlayer(players.getFirst());
        firstPlayer.setColor(Color.BLACK);
    }

    /**
     * Removes the player form the list of the players
     * @param player the player that we have to remove
     * */
    public void removePlayer(Player player){
        players.remove(player);
    }

    /**
     * Adds the color to the available colors
     * @param color the color that we have to add
     * */
    public void addToAvailableColors(Color color){
        availableColors.add(color);
    }

    @Override
    public String toString() {
        return "Game{" +
                "id=" + id +
               // ", availableColors=" + availableColors +
                ", players=" + players +
               // ", commonArea=" + commonArea +
               // ", maxPlayers=" + maxPlayers +
               // ", host=" + host +
                '}';
    }


    /**
     * Getters and Setters
     * */
    public GameNotifier getGameNotifier() {
        return gameNotifier;
    }

    public boolean isStarted() {   return started;    }

    public void setStarted(boolean started) {   this.started = started;    }

    /**
     * Check if the player passed is the host, return false if not
     * @param player the player to check
     * @return true if the player is the host
     * */
    public boolean isHost(Player player){
        return (player==this.getHost());
    }
}

