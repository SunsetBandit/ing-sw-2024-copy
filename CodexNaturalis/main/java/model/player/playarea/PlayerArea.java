package main.java.model.player.playarea;
import main.java.model.card.*;
import main.java.model.game.CommonArea;

import java.util.*;

public class PlayerArea {

    PlayableGrid gridOfCards;
    CommonArea commonArea;
    VerifierPlacement verifier;

    public PlayerArea(Integer maximumWidthOfTheGrid,Integer maximumHeightOfTheGrid,
                      CommonArea commonArea){
        gridOfCards = new PlayableGrid(maximumWidthOfTheGrid,maximumHeightOfTheGrid);
        verifier = new VerifierPlacement();
        this.commonArea = commonArea;
    }

    /**
     * @param starterCard The StarterCard to place at the beginning of a game
     * @param face Face of the card to place.
     * @throws RuntimeException Throws if the StarterCard is placed yet.
     */
    private void placeStarterCard(StarterCard starterCard, FaceCard face) throws RuntimeException{
        /*
        * halfX and halfY are defined in 2 ways because the values of the grid
        * might be even or odd. And with the natural casting by division in int
        * we lose an increment.
        * */
        int halfX = gridOfCards.getWidth() % 2 == 0 ? (gridOfCards.getWidth()/2)-1 : (gridOfCards.getWidth()/2);
        int halfY = gridOfCards.getHeight() % 2 == 0 ? (gridOfCards.getHeight()/2)-1 : (gridOfCards.getHeight()/2);
        if(gridOfCards.getOrigin() != null)
            throw new RuntimeException("StarterCard is placed yet.");
        gridOfCards.setOrigin(
                new PlayableCard(
                        starterCard,
                        commonArea.getFaceDownOfTheStarterCard(starterCard),
                        face,
                        new PlacementCard(halfX, halfY))
        );
    }

    /**
     * @param cardToPlace The card to place.
     * @throws RuntimeException Throws if a PlayingCard is placed yet in the placement defined.
     */
    private void placeCard(PlayableCard cardToPlace) throws RuntimeException{
        try{
            if (gridOfCards.getCard(cardToPlace.getPlacement()) != null)
                throw new RuntimeException("A PlayingCard is placed yet.");
            if(verifier.isEnableToPlaceACard(this.gridOfCards,cardToPlace)) {
                gridOfCards.putCard(cardToPlace);
                System.out.println(cardToPlace+" is placed.");
            }else {
                System.out.println(cardToPlace+" is not placed.");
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

    public static void main(String[] args) {
        /*try {
            CommonArea commonArea = new CommonArea(2,2,2,
                    "main/resources/cardDB.csv");
            Scanner input = new Scanner(System.in);
            String flag = null;
            ArrayList<PlayingCard> list= new ArrayList<>();
            PlayingCard c;
            do {
                c = commonArea.drawFromStarterDeck();
                if(c != null) {
                    System.out.println(c);
                    System.out.println(commonArea.getFaceDownOfTheStarterCard(c));
                    list.add(c);
                    System.out.println("Continue? y or n:");
                    flag = input.nextLine();
                }
                else{
                    System.out.println("Deck empty");
                }
            }
            while(Objects.equals(flag, "y") && !Objects.equals(c, null));
            for(PlayingCard card:list){
                System.out.println("------------");
                System.out.println(card);
            }
        }catch (RuntimeException exception) {
            System.out.println(exception.getMessage());
        }*/


        CommonArea commonArea = new CommonArea(2,2,2,
                "main/resources/cardDB.csv");
        PlayingCard starterCard = commonArea.drawFromStarterDeck();
        PlayerArea playerArea = new PlayerArea(5,5,commonArea);
        playerArea.placeStarterCard((StarterCard) starterCard,FaceCard.FACEUP);
        PlayingCard resourceCard = playerArea.commonArea.drawCardFromResourceDeck();
        PlayableCard card = new PlayableCard(resourceCard,new PlacementCard(-1,1));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(1,1));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(2,2));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(-1,-1));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(-2,-2));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(-2,-1));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(0,1));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(0,-1));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(1,0));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(1,-1));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(2,-2));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(-2,2));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(-2,0));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(2,0));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(0,2));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(0,-2));
        playerArea.placeCard(card);
        card = new PlayableCard(resourceCard,new PlacementCard(2,1));
        playerArea.placeCard(card);
        card = playerArea.gridOfCards.getCard(new PlacementCard(0,1));
        if(card != null)
            playerArea.placeCard(card);
        playerArea.gridOfCards.showGrid();

    }
}
