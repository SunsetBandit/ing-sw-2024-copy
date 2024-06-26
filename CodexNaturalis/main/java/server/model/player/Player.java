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

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;

public class Player implements Serializable {
   int maxWidthOfThePlayerArea = 100;
    int maxHeightOfThePlayerArea = 100;
   int maxNumOfPlayableCards = 50;
    int maxNumOfObjectives = 50;
  private  transient Socket heartbeatSocket; //transient?
  private  transient Socket heartbeatSocket2;
  private  transient ObjectOutputStream out ;
  private  transient ObjectInputStream in;


    boolean crashed = false;
    GameState gameState = GameState.LOBBY;

    private int placedcards=0;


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

    private CommonArea commonArea;


    /**
     * Each player has a nickname, a colour, a hand and a playing area.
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

    public void placeStarterCard(PlayableCard card) {
        playerArea.placeStarterCard(card);
        hand.dropCard(card);
    }

    /**
     * Place a card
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
     */
    public void setSecretObjective(ObjectiveCard card) {
        Iterator<ObjectiveCard> iterator = secretObjective.getCards();
        while (iterator.hasNext()) {
            ObjectiveCard toRemove = iterator.next();
            if (!toRemove.equals(card))
                secretObjective.dropCard(card);

        }
    }

    public ObjectiveCard getSecretObjective() {
        if (!secretObjective.isEmpty())
            return secretObjective.getCards().next();
        return null;
    }

    public int verifyObjectiveCard(ObjectiveCard card) {
       return playerArea.verifyObjectiveCard(card);
    }

    /**
     * Draw a card from a specific deck:
     */
    public void DrawResourceCardFromResourceDeck() throws DeckIsFinishedException {
        this.draw(Draw.RESOURCE_FROM_DECK, null);
    }

    public void DrawGoldCardFromGoldDeck() throws DeckIsFinishedException {
        this.draw(Draw.GOLD_FROM_DECK, null);
    }

    /**
     * Choose a card between the exposed ones:
     */
    //they throw get(index) exception: IndexOutOfBoundException
    public void DrawResourceCardFromCommonResource(Integer indexOfTheCommonCard)   {
        try {
            this.draw(Draw.RESOURCE_FROM_COMMON_AREA, indexOfTheCommonCard);
        } catch (DeckIsFinishedException e) {
            throw new RuntimeException(e);
        }
    }
    //they throw get(index) exception: IndexOutOfBoundException
    public void DrawGoldCardFromCommonGold(Integer indexOfTheCommonCard)  {
        try {
            this.draw(Draw.GOLD_FROM_COMMON_AREA, indexOfTheCommonCard);
        } catch (DeckIsFinishedException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Draw a card
     *
     * @param typeDraw    which deck to draw from
     * @param indexCommon which exposed card to choose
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

    public void setObjectiveCards(ArrayList<ObjectiveCard> obejectiveCards) {
        for (ObjectiveCard card : obejectiveCards) {
            secretObjective.putCard(card);
        }
    }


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

    public enum GameState{
        LOBBY,
        STARTERCARD,
        OBJECTIVE,
        MAINGAME,
        MIDTURN,
        ENDED
    }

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



