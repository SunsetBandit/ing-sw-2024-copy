package main.java.model.player;
import main.java.model.game.Color;
import main.java.model.card.*;
import main.java.model.game.CommonArea;
import main.java.model.game.Game;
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

    Player(String nickname, Color color, CommonArea commonArea,
           Integer maxWidthOfThePlayerArea, Integer maxHeightOfThePlayerArea,
           Integer maxNumOfPlayableCards, Integer maxNumOfObjectives){
        this.nickname = nickname;
        this.color = color;
        this.commonArea = commonArea;
        playerArea = new PlayerArea(maxWidthOfThePlayerArea,maxHeightOfThePlayerArea);
        hand = new Hand<>(maxNumOfPlayableCards);
        secretObjective = new Hand<>(maxNumOfObjectives);
    }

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

    public void DrawResourceCardFromResourceDeck(){
        this.draw(Draw.RESOURCE_FROM_DECK,null);
    }
    public void DrawGoldCardFromGoldDeck(){
        this.draw(Draw.GOLD_FROM_DECK,null);
    }
    public void DrawResourceCardFromCommonResource(Integer indexOfTheCommonCard){
        this.draw(Draw.RESOURCE_FROM_COMMON_AREA,indexOfTheCommonCard);
    }
    public void DrawResourceCardFromResourceDeck(Integer indexOfTheCommonCard){
        this.draw(Draw.RESOURCE_FROM_DECK,indexOfTheCommonCard);
    }

    private void draw(Draw typeDraw,Integer indexCommon){
        PlayableCard cardPlayable = new PlayableCard();
        switch (typeDraw){
            case RESOURCE_FROM_DECK -> {
                cardPlayable.setCard(commonArea.drawCardFromResourceDeck());
                cardPlayable.setCardFaceDown(commonArea.getFaceDownOfTheResourceCard(
                        cardPlayable.getCard()
                ));
                ;
            }
            case GOLD_FROM_DECK -> {
                cardPlayable.setCard(commonArea.drawFromCardGoldDeck());
                cardPlayable.setCardFaceDown(commonArea.getFaceDownOfTheGoldCard(
                        cardPlayable.getCard()
                ));
                ;
            }
            case RESOURCE_FROM_COMMON_AREA -> {
                cardPlayable.setCard(commonArea.drawCommonResourceCard(indexCommon));
                cardPlayable.setCardFaceDown(commonArea.getFaceDownOfTheResourceCard(
                        cardPlayable.getCard()
                ));
                ;
            }
            case GOLD_FROM_COMMON_AREA -> {
                cardPlayable.setCard(commonArea.drawCommonGoldCard(indexCommon));
                cardPlayable.setCardFaceDown(commonArea.getFaceDownOfTheGoldCard(
                        cardPlayable.getCard()
                ));
                ;
            }
            default -> throw new IllegalStateException("Unexpected value: " + typeDraw);
        }
        hand.putCard(cardPlayable);
    }

    public void setStarterCard(StarterCard starterCard){
        PlayableCard cardPlayable = new PlayableCard(starterCard);
        hand.putCard(cardPlayable);
    }

    public boolean placeStarterCard(PlayableCard card) {
        if (card.getPlacement() != null && card.getFace() != null) {
            playerArea.placeCard(card);
            hand.dropCard(card);
            return true;
        }
        return false;
    }

    public boolean place(PlayableCard card){
        if(card.getPlacement()!=null && card.getFace()!=null) {
            playerArea.placeCard(card);
            hand.dropCard(card);
            return true;
        }
        return false;
    }

    public void setObjectiveCards(ArrayList<ObjectiveCard> cards){
        for(ObjectiveCard card:cards){
            secretObjective.putCard(card);
        }
    }
    public Iterator<ObjectiveCard> getObjectiveCards() {
        return secretObjective.getCards();
    }

    public void setSecretObjective(ObjectiveCard card) {
        while(secretObjective.getCards().hasNext()){
            ObjectiveCard toRemove = secretObjective.getCards().next();
            if(!toRemove.equals(card))
                secretObjective.getCards().remove();
        }
    }

    public ObjectiveCard getSecretObjective() {
        if(!secretObjective.isEmpty())
            return secretObjective.getCards().next();
        return null;
    }

    public Integer getScore(){ return playerArea.getScore();}
}