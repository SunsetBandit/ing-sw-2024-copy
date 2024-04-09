package main.java.model.player.playarea;
import main.java.model.card.*;
import main.java.model.game.CommonArea;

import java.util.*;

public class PlayerArea {
    private final PlayableGrid gridOfCards;
    private final VerifierPlacement verifier;
    private Integer score;

    public PlayerArea(Integer maximumWidthOfTheGrid,Integer maximumHeightOfTheGrid){
        gridOfCards = new PlayableGrid(maximumWidthOfTheGrid,maximumHeightOfTheGrid);
        verifier = new VerifierPlacement();
        score = 0;
    }

    /**
     * @param starterCard The StarterCard to place at the beginning of a game.
     * @throws RuntimeException Throws if the StarterCard is placed yet.
     */
    public void placeStarterCard(PlayableCard starterCard) throws RuntimeException{
        /*
        * halfX and halfY are defined in 2 ways because the values of the grid
        * might be even or odd. And with the natural casting by division in int
        * we lose an increment.
        * */
        int halfX = gridOfCards.getWidth() % 2 == 0 ? (gridOfCards.getWidth()/2)-1 : (gridOfCards.getWidth()/2);
        int halfY = gridOfCards.getHeight() % 2 == 0 ? (gridOfCards.getHeight()/2)-1 : (gridOfCards.getHeight()/2);
        if(gridOfCards.getOrigin() != null)
            throw new RuntimeException("StarterCard is placed yet.");
        starterCard.setPlacement(new PlacementCard(halfX, halfY));
        gridOfCards.setOrigin(starterCard);
    }



    /**
     * @param cardToPlace The card to place.
     * @throws RuntimeException Throws if a PlayingCard is placed yet in the placement defined.
     */
    public void placeCard(PlayableCard cardToPlace) throws RuntimeException{
        try{
            if (gridOfCards.getCard(cardToPlace.getPlacement()) != null)
                throw new RuntimeException("A PlayableCard is placed yet.");
            if(verifier.isEnableToPlaceACard(gridOfCards,cardToPlace)) {
                if(cardToPlace.getFace()==FaceCard.FACEUP)
                    score += gridOfCards.collectPointsOfACard(cardToPlace.getCard());
                gridOfCards.putCard(cardToPlace);
            }
        }catch (RuntimeException e){
            System.out.println(e.getMessage());
        }
    }

    private void showGrid(){
        for(int x=0;x<=gridOfCards.getWidth()-1;x++){
            System.out.println("\n----------------");
            for(int y=0;y<=gridOfCards.getHeight()-1;y++) {
                if(gridOfCards.getCard(new PlacementCard(x,y)) == null)
                    System.out.print("<>");
                else
                    System.out.print("<"+gridOfCards.getCard(new PlacementCard(x,y)).toString()+">");
            }
        }
    }

    public Integer getScore() {
        return score;
    }

    public static void main(String[] args) {
        /*
        * sistemare il tipo di istanza della carta che viene pescata.
        * */
        CommonArea commonArea = new CommonArea(2,2,2,
                "main/resources/cardDB.csv");
        PlayingCard starterCard = commonArea.drawFromStarterDeck();
        System.out.println(starterCard);
        PlayerArea playerArea = new PlayerArea(45,45);
        playerArea.placeStarterCard(
                new PlayableCard(starterCard,
                        commonArea.getFaceDownOfTheStarterCard(starterCard),
                        FaceCard.FACEUP));

        ResourceCard resourceCard = commonArea.drawCardFromResourceDeck();
        PlayableCard card = new PlayableCard(resourceCard,
                commonArea.getFaceDownOfTheGoldCard(resourceCard),
                FaceCard.FACEUP,
                new PlacementCard(1,1));
        playerArea.placeCard(card);
        GoldCard goldCard = commonArea.drawFromCardGoldDeck();
        card = new PlayableCard(goldCard,
                commonArea.getFaceDownOfTheGoldCard(goldCard),
                FaceCard.FACEUP,
                new PlacementCard(-1,1));
        playerArea.placeCard(card);
        do{
        resourceCard = commonArea.drawCardFromResourceDeck();
        }while(resourceCard.getPoints()==0);
        card = new PlayableCard(resourceCard,
                commonArea.getFaceDownOfTheGoldCard(goldCard),
                FaceCard.FACEUP,
                new PlacementCard(-2,2));
        playerArea.placeCard(card);
        playerArea.gridOfCards.showGrid();
        System.out.println("score:"+playerArea.getScore());
        commonArea.printSizeDecks();
    }
}
