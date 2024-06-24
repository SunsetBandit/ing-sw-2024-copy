package main.java.server.model.game;

import main.java.Exceptions.*;
import main.java.server.model.card.ObjectiveCard;
import main.java.server.model.player.Player;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

public class Game implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private boolean started = false;

    private GameNotifier gameNotifier = new GameNotifier(this);

    private int id = 0;

    private ArrayList<Color> availableColors;

    private ArrayList<Player> players;

    private CommonArea commonArea;

    private int maxPlayers = 4;

    private Player host;

    private FirstPlayer firstPlayer;

    public Game(Player host, int id) {
        this.initializeCommonArea();
        this.initializeGame(host);
        this.id = id;
    }

    private static class FirstPlayer implements Serializable{
        private Player player;
        private Color color;

        FirstPlayer() {
        }

        FirstPlayer(Player player, Color color) {
            this.player = player;
            this.color = color;
        }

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

        /*riporto path relativi, ho dovuto mettere quelli assoluti per poter andare avanti a fare altro prchè altrimenti non mi girava il codice
                "main/resources/json/resource.json",
                "main/resources/json/gold.json",
                "main/resources/json/starter.json",
                "main/resources/json/objective.json");

         */
    }

    private void initializeGame() {
        players = new ArrayList<>();
        firstPlayer = new FirstPlayer();
    }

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

    public void addPlayer(Player player) {
        players.add(player);
        player.setCommonArea(commonArea);
    }

    public Player getPlayerByNickname(String nickname)throws PlayerUndefinedException {
        for (Player player : players) {
            if (Objects.equals(player.getNickname(), nickname)) return player;
        }
        throw new PlayerUndefinedException("There is no player with Nickname: " + nickname);
    }

    public Player getPlayerByColor(Color color) throws PlayerUndefinedException {
        for (Player player : players) {
            if (player.getColor() == color) return player;
        }
        throw new PlayerUndefinedException("There is no player associated with: " + color);
    }

    /**
     * @param player player to set a color
     * @param color  color associates to the token of the palyer
     * @throws ColorAlreadyTakenException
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

    public void shufflePlayers() throws NoPlayersInitializedException {
        if (players == null) throw new NoPlayersInitializedException("there are no player to shuffle.");
        Collections.shuffle(players);
        firstPlayer.setPlayer(players.getFirst());
        firstPlayer.setColor(Color.BLACK);
    }

    public void removePlayer(Player player){
        players.remove(player);
    }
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

    public GameNotifier getGameNotifier() {
        return gameNotifier;
    }

    public boolean isStarted() {   return started;    }

    public void setStarted(boolean started) {   this.started = started;    }

    public boolean isHost(Player player){
        return (player==this.getHost());
    }
}

