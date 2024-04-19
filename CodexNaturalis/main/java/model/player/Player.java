package main.java.model.player;

import main.java.model.game.Color;
import main.java.model.card.*;
import main.java.model.game.CommonArea;
import main.java.model.player.playarea.PlayableCard;
import main.java.model.player.playarea.PlayerArea;

import java.util.ArrayList;
import java.util.Iterator;

public class Player {


    /**
     * Identifies the player in the game.
     */
    private final String nickname;

    /**
     * Color associates to a player in the score track.
     */
    private Color color;

    /**
     * Own area of the player to locate cards.
     */
    private final PlayerArea playerArea;

    /**
     * Own hand, maximum 3 cards to place in the grid.
     */
    private final Hand<PlayableCard> hand;

    /**
     * Secret ObjectiveCard card to choose at the beginning of the game
     * between 2 ObjectiveCard cards.
     */
    private final Hand<ObjectiveCard> secretObjective;

    private final CommonArea commonArea;

    /** Each player has a nickname, a colour, a hand and a playing area.*/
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

    /** Getters and setters: */
    public String getNickname() {
        return nickname;
    }
    public Color getColor() {
        return color;
    }
    public void setColor(Color color) {
        this.color = color;
    }
    public Iterator<PlayableCard> getHand() {
        return hand.getCards();
    }

    /** Draw a card from a specific deck: */
    public void DrawResourceCardFromResourceDeck() {
        this.draw(Draw.RESOURCE_FROM_DECK, null);
    }
    public void DrawGoldCardFromGoldDeck() {
        this.draw(Draw.GOLD_FROM_DECK, null);
    }

    /** Choose a card between the exposed ones: */
    public void DrawResourceCardFromCommonResource(Integer indexOfTheCommonCard) {
        this.draw(Draw.RESOURCE_FROM_COMMON_AREA, indexOfTheCommonCard);
    }
    public void DrawResourceCardFromResourceDeck(Integer indexOfTheCommonCard) {
        this.draw(Draw.RESOURCE_FROM_DECK, indexOfTheCommonCard);
    }

    /** Draw a card
     * @param typeDraw which deck to draw from
     * @param indexCommon which exposed card to choose */
    private void draw(Draw typeDraw, Integer indexCommon) {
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

    public void setStarterCard(StarterCard starterCard) {
        PlayableCard cardPlayable = new PlayableCard(starterCard);
        hand.putCard(cardPlayable);
    }

    public void placeStarterCard(PlayableCard card) {
        playerArea.placeStarterCard(card);
        hand.dropCard(card);
    }

    /** Place a card */
    public boolean place(PlayableCard card) {
        if (card.getPlacement() != null) {
            playerArea.placeCard(card);
            hand.dropCard(card);
            return true;
        }
        return false;
    }

    public void setObjectiveCards(ArrayList<ObjectiveCard> cards) {
        for (ObjectiveCard card : cards) {
            secretObjective.putCard(card);
        }
    }

    public Iterator<ObjectiveCard> getObjectiveCards() {
        return secretObjective.getCards();
    }

    /** Set the chosen objective from the two. */
    public void setSecretObjective(ObjectiveCard card) {
        Iterator<ObjectiveCard> iterator = this.getObjectiveCards();
        while (iterator.hasNext()) {
            ObjectiveCard toRemove = iterator.next();
            if (!toRemove.equals(card))
                secretObjective.getCards().remove();
        }
    }

    public ObjectiveCard getSecretObjective() {
        if (!secretObjective.isEmpty())
            return secretObjective.getCards().next();
        return null;
    }

    public Integer getScore() {
        return playerArea.getScore();
    }

    public PlayerArea getPlayerArea() {
        return playerArea;
    }

    public void verifyObjectiveCard(ObjectiveCard card) {
        playerArea.verifyObjectiveCard(card);
    }

    enum Draw {
        RESOURCE_FROM_DECK,
        GOLD_FROM_DECK,
        RESOURCE_FROM_COMMON_AREA,
        GOLD_FROM_COMMON_AREA
    }
    public String toString(){
        return
                "[ Nickname: "+ nickname+
                ", Color: "+ color+ " ]";
    }

    public void setCommonArea(CommonArea c){
        this.commonArea= c;
    }

}