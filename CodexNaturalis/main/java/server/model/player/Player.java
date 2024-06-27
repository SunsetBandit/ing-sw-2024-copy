package main.java.server.model.player;

import main.java.Exceptions.DeckIsFinishedException;
import main.java.Exceptions.GoldCostException;
import main.java.server.model.card.ObjectiveCard;
import main.java.server.model.card.StarterCard;
import main.java.server.model.game.Color;
import main.java.server.model.game.CommonArea;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.model.player.playarea.PlayerArea;
import main.java.server.remoteInterfaces.SkeletonInterface;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;

public class Player implements Serializable {
    @Serial
    /**
     * Identifies the class serializable
     * */
    private static final long serialVersionUID = 1L;
    /**
     * Max width of the player Area
     * */
    int maxWidthOfThePlayerArea = 100;
    /**
     * Max height of the player area
     * */
    int maxHeightOfThePlayerArea = 100;
    /**
     * Max number of playable cards
     * */
    int maxNumOfPlayableCards = 50;
    /**
     * Max number of objectives
     * */
    int maxNumOfObjectives = 50;
    /**
     * First heart beat for the socket
     * */
    private  transient Socket heartbeatSocket; //transient?
    /**
     * Second heart beat for the socket
     * */
    private  transient Socket heartbeatSocket2;
    /**
     * Object output stream to communicate for socket
     * */
    private  transient ObjectOutputStream out ;
    /**
     * Object input stream to communicate for socket
     * */
    private  transient ObjectInputStream in;
    /**
     * Boolean check to see if the player is crashed
     * */
    boolean crashed = false;
    /**
     * Initializing the state of the player as lobby
     * */
    GameState gameState = GameState.LOBBY;
    /**
     * Number of placed cards
     * */
    private int placedcards=0;
    /**
     * Client associated to the player
     * */
    private SkeletonInterface client = null;
    /**
     * Identifies the player in the game.
     */
    private String nickname;
    /**
     * Color associates to a player in the score track.
     */
    private Color color;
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
     * The common area associated to the player
     * */
    private CommonArea commonArea;

    /**
     * Each player has a nickname, a colour, a hand and a playing area.
     * Down here there are some constructors that they will initialize all the attributes
     * of a player following the needs of the case.
     */

    public Player(String nickname) {
        this.nickname = nickname;
    }

    public Player(String nickname, PlayerArea playerArea) {
        this.nickname = nickname;
        this.playerArea = playerArea;
    }

    public Player(String nickname, SkeletonInterface client) {
        this.nickname = nickname;
        this.client = client;
        playerArea = new PlayerArea(maxWidthOfThePlayerArea, maxHeightOfThePlayerArea);
        hand = new Hand<>(maxNumOfPlayableCards);
        secretObjective = new Hand<>(maxNumOfObjectives);
    }

    public Player(CommonArea commonArea,
                  Integer maxWidthOfThePlayerArea, Integer maxHeightOfThePlayerArea,
                  Integer maxNumOfPlayableCards, Integer maxNumOfObjectives) {
        this.commonArea = commonArea;
        playerArea = new PlayerArea(maxWidthOfThePlayerArea, maxHeightOfThePlayerArea);
        hand = new Hand<>(maxNumOfPlayableCards);
        secretObjective = new Hand<>(maxNumOfObjectives);
    }

    public Player(String nickname, Color color, CommonArea commonArea,
                  Integer maxWidthOfThePlayerArea, Integer maxHeightOfThePlayerArea,
                  Integer maxNumOfPlayableCards, Integer maxNumOfObjectives) {
        this.nickname = nickname;
        this.color = color;
        this.commonArea = commonArea;
        playerArea = new PlayerArea(maxWidthOfThePlayerArea, maxHeightOfThePlayerArea);
        hand = new Hand<>(maxNumOfPlayableCards);
        secretObjective = new Hand<>(maxNumOfObjectives);
    }

    /**
     * Getters and setters:
     */

    public String getNickname() {
        return nickname;
    }

    public Hand getObjectHand(){return hand;}

    public Hand getObjectObjectiveHand(){return secretObjective;}

    public Color getColor() {
        return color;
    }

    public Iterator<PlayableCard> getHand() {
        return hand.getCards();
    }

    public ArrayList<PlayableCard> getHandAsArrayList() {
        return hand.getCardsAsList();
    }

    public Integer getScore() {
        return playerArea.getScore();
    }

    public PlayerArea getPlayerArea() {
        return playerArea;
    }

    public ArrayList<ObjectiveCard> getObjectiveCards() {
        return secretObjective.getCardsAsList();
    }

    public CommonArea getCommonArea() {
        return commonArea;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public void setCommonArea(CommonArea commonArea) {
        this.commonArea = commonArea;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public void setHand(Hand<PlayableCard> hand) {
        this.hand = hand;
    }

    public void setPlayerArea(PlayerArea playerArea) {
        this.playerArea = playerArea;
    }

    public void setSecretObjective(Hand<ObjectiveCard> secretObjective) {
        this.secretObjective = secretObjective;
    }

    public void setStarterCard(StarterCard starterCard) {
        PlayableCard cardPlayable = new PlayableCard(starterCard);
        hand.putCard(cardPlayable);
    }

    /**
     * Places the starter card on the Player area
     * @param card the card we will place
     * */
    public void placeStarterCard(PlayableCard card) {
        playerArea.placeStarterCard(card);
        hand.dropCard(card);
    }

    /**
     * Place a card
     * @param card  the card that we will place
     * @throws RuntimeException Runtime exception
     * @throws  GoldCostException in the case where the cost of the gold card isn't reached
     */
    public boolean place(PlayableCard card) throws RuntimeException, GoldCostException {
        try {
            if (card.getPlacement() != null) {
                playerArea.placeCard(card);
                hand.dropCard(card);
                return true;
            }

            return false;
        }catch(RuntimeException e){
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * Set the chosen objective from the two.
     * @param card the objective card that we choose to take
     */
    public void setSecretObjective(ObjectiveCard card) {
        Iterator<ObjectiveCard> iterator = secretObjective.getCards();
        while (iterator.hasNext()) {
            ObjectiveCard toRemove = iterator.next();
            if (!toRemove.equals(card))
                secretObjective.dropCard(card);

        }
    }

    /**
     * Getter of secret objective
     * */
    public ObjectiveCard getSecretObjective() {
        if (!secretObjective.isEmpty())
            return secretObjective.getCards().next();
        return null;
    }

    /**
     * Calls a method from the player's area and checks whether the parameters of the objective card
     * are respected so has to add points to the player
     * @param card the objective card
     * */
    public int verifyObjectiveCard(ObjectiveCard card) {
       return playerArea.verifyObjectiveCard(card);
    }

    /**
     * Draw a card from a specific deck: resource deck orr gold deck
     */
    public void DrawResourceCardFromResourceDeck() throws DeckIsFinishedException {
        this.draw(Draw.RESOURCE_FROM_DECK, null);
    }

    public void DrawGoldCardFromGoldDeck() throws DeckIsFinishedException {
        this.draw(Draw.GOLD_FROM_DECK, null);
    }

    /**
     * Choose a card between the exposed ones: resource common deck or gold common deck.
     * They will throw IndexOutOfBoundException in case the Index of the card to draw is not correct
     */
    public void DrawResourceCardFromCommonResource(Integer indexOfTheCommonCard)   {
        try {
            this.draw(Draw.RESOURCE_FROM_COMMON_AREA, indexOfTheCommonCard);
        } catch (DeckIsFinishedException e) {
            throw new RuntimeException(e);
        }
    }

    public void DrawGoldCardFromCommonGold(Integer indexOfTheCommonCard)  {
        try {
            this.draw(Draw.GOLD_FROM_COMMON_AREA, indexOfTheCommonCard);
        } catch (DeckIsFinishedException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Draw a card from the deck or from the two card, gold or resource,on the field.
     * @param typeDraw    which deck to draw from
     * @param indexCommon which exposed card to choose
     * @throws DeckIsFinishedException when the deck is finisched
     */
    private void draw(Draw typeDraw, Integer indexCommon) throws DeckIsFinishedException {
        PlayableCard cardPlayable = new PlayableCard();
        switch (typeDraw) {
            case RESOURCE_FROM_DECK -> {
                cardPlayable.setCard(commonArea.drawCardFromResourceDeck());
            }
            case GOLD_FROM_DECK -> {
                cardPlayable.setCard(commonArea.drawFromCardGoldDeck());
            }
            case RESOURCE_FROM_COMMON_AREA -> {
                cardPlayable.setCard(commonArea.drawCommonResourceCard(indexCommon));
            }
            case GOLD_FROM_COMMON_AREA -> {
                cardPlayable.setCard(commonArea.drawCommonGoldCard(indexCommon));
            }
            default -> throw new IllegalStateException("Unexpected value: " + typeDraw);
        }
        hand.putCard(cardPlayable);
    }

    /**
     * Setter of the secret objective card
     * @param objectiveCards the options of the objective cards
     * */
    public void setObjectiveCards(ArrayList<ObjectiveCard> objectiveCards) {
        for (ObjectiveCard card : objectiveCards) {
            secretObjective.putCard(card);
        }
    }

    /**
     * The enum draw is used to understand the type of player's draw
     * */
    enum Draw {
        RESOURCE_FROM_DECK,
        GOLD_FROM_DECK,
        RESOURCE_FROM_COMMON_AREA,
        GOLD_FROM_COMMON_AREA
    }

    public String toString() {
        return
                "Nickname: " + nickname +
                      ", Color: " + color;

  }

    /**
     * Getter and Setters
     * */

    public SkeletonInterface getClient() {
        return client;
    }

    public void setClient(SkeletonInterface client) {
        this.client = client;
    }

    public boolean isCrashed() {
        return crashed;
    }

    public void setCrashed(boolean crashed) {
        this.crashed = crashed;
    }

    /**
     * The public enum GameState is used to keep track of the state of the game
     * */
    public enum GameState{
        LOBBY,
        STARTERCARD,
        OBJECTIVE,
        MAINGAME,
        MIDTURN,
        ENDED
    }

    /**
     * Getters and Setters
     * */

    public GameState getGameState() {
        return gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    public int getPlacedcards() {
        return placedcards;
    }

    public void setPlacedcards(int placedcards) {
        this.placedcards = placedcards;
    }

    public Socket getHeartbeatSocket() {
        return heartbeatSocket;
    }

    public synchronized void setHeartbeatSocket(Socket heartbeatSocket, Socket heartbeatSocket2) {
        this.heartbeatSocket = heartbeatSocket;
        this.heartbeatSocket2= heartbeatSocket2;
        try {
            this.out = new ObjectOutputStream(heartbeatSocket.getOutputStream());
            this.in = new ObjectInputStream(heartbeatSocket2.getInputStream());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized ObjectOutputStream getOut() {
        return this.out;
    }

    public synchronized ObjectInputStream getIn(){return this.in; }


}



